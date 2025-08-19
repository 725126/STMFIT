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
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.service.CategoryService;

import java.time.LocalDateTime;
import java.util.List;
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
//    @Override
//    @Transactional
//    public void saveCategoryList(List<CategoryDTO> categories, Long cid) {
//        // 공통 커뮤니티 ID로 조회
//        Community community = communityRepository.findById(cid)
//                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다: " + cid));
//
//        log.info("categories: {}", categories);
//
//
//        // 기존 카테고리 전체 조회
//        List<Category> existing = categoryRepository.findByCommunity(community);
//
//        // 클라이언트에서 보낸 caId 목록
//        Set<Long> incomingIds = categories.stream()
//                .map(CategoryDTO::getCaId)
//                .filter(Objects::nonNull)
//                .collect(Collectors.toSet());
//
////        // 삭제 대상: 기존 DB에 있는데, 클라이언트에 없는 것
////        List<Category> toDelete = existing.stream()
////                .filter(cat -> !incomingIds.contains(cat.getCaId()))
////                .toList();
////
////        categoryRepository.deleteAll(toDelete); // 일괄 삭제
//
//        // 업데이트 or 새로 추가
//        for (CategoryDTO dto : categories) {
//            if (dto.getCaId() != null) {
//                // 기존 카테고리 → 업데이트
//                categoryRepository.findById(dto.getCaId()).ifPresent(category -> {
//                    category.changeName(dto.getCaName());
//                    category.changeSortOrder(dto.getSortOrder());
//                    category.changeOperatorOnly(dto.isOperatorOnly());
//                    categoryRepository.save(category);
//                });
//            } else {
//                // 새 카테고리 → 삽입
//                Category newCategory = Category.builder()
//                        .caName(dto.getCaName())
//                        .sortOrder(dto.getSortOrder())
//                        .operatorOnly(dto.isOperatorOnly())
//                        .community(community)
//                        .build();
//                categoryRepository.save(newCategory);
//            }
//        }
//    }

}
