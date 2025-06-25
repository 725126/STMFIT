package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.CategoryDTO;
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.service.CategoryService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CommunityRepository communityRepository;

    @Override
    public void saveCategoryList(List<CategoryDTO> categories, Long cid) {
        // 공통 커뮤니티 ID로 조회
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다: " + cid));

        for (CategoryDTO dto : categories) {
            if (dto.getCaId() != null) {
                // 기존 카테고리 → 업데이트
                categoryRepository.findById(dto.getCaId()).ifPresent(category -> {
                    category.changeName(dto.getCaName());
                    category.changeSortOrder(dto.getSortOrder());
                    categoryRepository.save(category);
                });
            } else {
                // 새 카테고리 → 삽입
                Category newCategory = Category.builder()
                        .caName(dto.getCaName())
                        .sortOrder(dto.getSortOrder())
                        .community(community)
                        .build();
                categoryRepository.save(newCategory);
            }
        }
    }
}
