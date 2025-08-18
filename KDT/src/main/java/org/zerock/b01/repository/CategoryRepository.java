package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Visibility;

import java.time.LocalDateTime;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByCommunityOrderBySortOrderAsc(Community community);

    @Query("""
                 SELECT c FROM Category c
                  WHERE c.community = :community
                    AND c.visibility <> :visibility
                  ORDER BY c.sortOrder ASC
            """)
    List<Category> findCategoriesByCommunityAndVisibility(
            @Param("community") Community community,
            @Param("visibility") Visibility visibility
    );

    @Query("""
                SELECT c FROM Category c
                 WHERE c.community = :community
                   AND c.visibility = 'PUBLIC'
                 ORDER BY c.sortOrder ASC
            """)
    List<Category> findPublicCategoriesByCommunity(@Param("community") Community community);


    List<Category> findByCommunity(Community community);

    // 카테고리 삭제 (소프트)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                UPDATE Category c
                   SET c.visibility = :visibility,
                       c.deleteDueAt  = :deleteDueAt
                 WHERE c.caId IN :caIds
           """)
    int updateVisibilityByIds(@Param("caIds") List<Long> caIds,
                              @Param("visibility") Visibility visibility,
                              @Param("deleteDueAt") LocalDateTime deleteDueAt);

}
