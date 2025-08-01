package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.CategoryDTO;
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.service.CategoryService;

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

    @Override
    @Transactional
    public void saveCategoryList(List<CategoryDTO> categories, Long cid) {
        // 공통 커뮤니티 ID로 조회
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다: " + cid));

        log.info("categories: {}", categories);


        // 기존 카테고리 전체 조회
        List<Category> existing = categoryRepository.findByCommunity(community);

        // 클라이언트에서 보낸 caId 목록
        Set<Long> incomingIds = categories.stream()
                .map(CategoryDTO::getCaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 삭제 대상: 기존 DB에 있는데, 클라이언트에 없는 것
        List<Category> toDelete = existing.stream()
                .filter(cat -> !incomingIds.contains(cat.getCaId()))
                .toList();

        categoryRepository.deleteAll(toDelete); // 일괄 삭제

        // 업데이트 or 새로 추가
        for (CategoryDTO dto : categories) {
            if (dto.getCaId() != null) {
                // 기존 카테고리 → 업데이트
                categoryRepository.findById(dto.getCaId()).ifPresent(category -> {
                    category.changeName(dto.getCaName());
                    category.changeSortOrder(dto.getSortOrder());
                    category.changeOperatorOnly(dto.isOperatorOnly());
                    categoryRepository.save(category);
                });
            } else {
                // 새 카테고리 → 삽입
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
}
