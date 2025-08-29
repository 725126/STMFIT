package org.zerock.b01.repository;

import org.springframework.data.domain.Pageable;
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

    @Query("""
                SELECT c FROM Category c
                 WHERE c.community = :community
                   AND c.visibility = 'DELETED'
                 ORDER BY c.modDate DESC
            """)
    List<Category> findDeleteCategoriesByCommunity(@Param("community") Community community);

    @Query("""
                SELECT c FROM Category c
                 WHERE c.community = :community
                   AND c.visibility = 'PENDING_RESTORE'
                 ORDER BY c.modDate DESC
            """)
    List<Category> findRestoreCategoriesByCommunity(@Param("community") Community community);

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

    // 특정 커뮤니티의 공개(PUBLIC) 아닌 카테고리 수
    @Query("""
        SELECT COUNT(c)
          FROM Category c
         WHERE c.community.cId = :communityId
           AND c.visibility <> 'PUBLIC'
    """)
    long countNonPublicByCommunityId(@Param("communityId") Long communityId);

    // 카테고리 물리 삭제
    @Query("""
        SELECT c.caId FROM Category c
        WHERE c.visibility = org.zerock.b01.domain.Visibility.DELETED
          AND c.deleteDueAt IS NOT NULL
          AND c.deleteDueAt <= :now
        ORDER BY c.caId ASC
    """)
    List<Long> findDeletableCategoryIds(@Param("now") LocalDateTime now, Pageable limit);

    @Query("SELECT COUNT(p) FROM Post p WHERE p.category.caId = :caId")
    long countPostsInCategory(@Param("caId") Long caId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Category c WHERE c.caId IN :ids")
    void deleteCategoriesByIds(@Param("ids") List<Long> ids);

    // 카테고리 복원
    // restoreDueAt <= now 인 PENDING_RESTORE 카테고리 찾기
    @Query("SELECT c.caId FROM Category c WHERE c.visibility = 'PENDING_RESTORE' AND c.restoreDueAt <= :now")
    List<Long> findRestorableCategoryIds(@Param("now") LocalDateTime now, Pageable pageable);

    @Modifying
    @Query("UPDATE Category c SET c.visibility = 'PUBLIC', c.restoreDueAt = null WHERE c.caId IN :ids")
    void restoreCategoriesByIds(@Param("ids") List<Long> ids);
}
