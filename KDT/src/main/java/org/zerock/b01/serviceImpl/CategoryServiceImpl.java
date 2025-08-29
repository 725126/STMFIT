package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Visibility;
import org.zerock.b01.dto.CategoryDTO;
import org.zerock.b01.dto.RestoreResult;
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.service.CategoryService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class CategoryServiceImpl implements CategoryService {
    private static final Logger log = LogManager.getLogger(CategoryServiceImpl.class);
    private final CategoryRepository categoryRepository;
    private final CommunityRepository communityRepository;
    private final PostRepository postRepository;

    // 카테고리 목록 수정
    @Override
    @Transactional
    public void saveCategoryList(List<CategoryDTO> categories, Long cid) {
        // 0) 커뮤니티 조회
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다: " + cid));

        // 1) 기존 카테고리 조회
        List<Category> existing = categoryRepository.findPublicCategoriesByCommunity(community);

        // 2) 클라이언트에서 온 caId 집합
        Set<Long> incomingIds = categories.stream()
                .map(CategoryDTO::getCaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 3) 삭제 대상 산출
        List<Category> toDelete = existing.stream()
                .filter(cat -> !incomingIds.contains(cat.getCaId()))
                .toList();

        if (!toDelete.isEmpty()) {
            // 3-1) id 목록 추출
            List<Long> caIds = toDelete.stream()
                    .map(Category::getCaId)
                    .toList();

            log.info("삭제 대상 카테고리: {}", caIds.toString());

            // 3-2) 게시글 먼저 소프트 삭제 → 일관성 유지
            int updatedPostCount = postRepository.updateVisibilityByCategoryIds(caIds, Visibility.DELETED, LocalDateTime.now().plusDays(7));
            if (updatedPostCount != caIds.size()) {
                log.warn("[카테고리 수정] 해당 카테고리 게시글 삭제됨 (소프트): {} / {}", updatedPostCount, caIds.size());
            }

            // 3-3) 카테고리 소프트 삭제
            int updatedCategoryCount = categoryRepository.updateVisibilityByIds(caIds, Visibility.DELETED, LocalDateTime.now().plusDays(7));
            if (updatedCategoryCount != caIds.size()) {
                log.warn("[카테고리 수정] 카테고리 삭제됨 (소프트): {} / {}", updatedCategoryCount, caIds.size());
            }
        }

        // 4) 업데이트 or 새로 추가
        for (CategoryDTO dto : categories) {
            if (dto.getCaId() != null) {
                // 기존 → 수정
                categoryRepository.findById(dto.getCaId()).ifPresent(category -> {
                    category.changeName(dto.getCaName());
                    category.changeSortOrder(dto.getSortOrder());
                    category.changeOperatorOnly(dto.isOperatorOnly());
                    // 필요 시 복구 로직: 삭제되어 있던 걸 다시 살리는 경우
                    // if (category.getVisibility() == Visibility.DELETED) category.setVisibility(Visibility.PUBLIC);
                    categoryRepository.save(category);
                });
            } else {
                // 신규 → 삽입 (기본 visibility = PUBLIC)
                Category newCategory = Category.builder()
                        .caName(dto.getCaName())
                        .sortOrder(dto.getSortOrder())
                        .operatorOnly(dto.isOperatorOnly())
                        .community(community)
                        .build();
                categoryRepository.save(newCategory);
            }
        }
    }

    /**
     * 카테고리(및 소속 게시글) 복원
     * - 대상 카테고리가 존재해야 함
     * - 이미 PUBLIC이면 409 충돌로 간주 (비즈니스 에러)
     * - 카테고리 visibility = PUBLIC
     * - 카테고리 소속 게시글: DELETED -> PUBLIC, deleteDueAt = null
     */
    @Override
    @Transactional
    public RestoreResult restoreCategory(Long caId) {
        Category category = categoryRepository.findById(caId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다. caId=" + caId));

        if (category.getVisibility() == Visibility.PUBLIC) {
            // 컨트롤러에서 409로 변환하도록 런타임 예외 던짐
            throw new IllegalStateException("이미 복원된 카테고리입니다.");
        }

        // 1) 카테고리 복원
        category.setVisibility(Visibility.PENDING_RESTORE);
        category.cleanDeleteDueAt();
        category.setRestoreDueAtPlus7Days();

        // 2) 소속 게시글 복원
        int restoredPostCount = postRepository.updateVisibilityAndDeleteDueAtByCategory(
                caId,
                Visibility.DELETED,
                Visibility.PENDING_RESTORE,
                null
        );

        return new RestoreResult(caId, restoredPostCount);
    }

    @Override
    @Transactional
    public void updateColor(Long caId, String colorHex) {
        // 검증: ^#(?:[0-9a-fA-F]{3}){1,2}$ 등
        if (colorHex == null || !colorHex.matches("^#(?:[0-9a-fA-F]{3}){1,2}$")) {
            throw new IllegalArgumentException("Invalid hex color");
        }
        // 3자리 → 6자리 확장
        if (colorHex.length() == 4) {
            String r = colorHex.substring(1,2); String g = colorHex.substring(2,3); String b = colorHex.substring(3,4);
            colorHex = "#" + r + r + g + g + b + b;
        }
        Category cat = categoryRepository.findById(caId)
                .orElseThrow(() -> new NoSuchElementException("Category not found"));
        cat.setColorHex(colorHex.toLowerCase());
        // JPA flush by transaction
    }
}
