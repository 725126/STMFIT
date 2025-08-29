package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.*;
import org.zerock.b01.service.AllSearch;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>, AllSearch {
    @Query("select p from Post p where p.writer.uId =:uId")
    List<Post> findByUIdForPost(String uId);

    @Query("select p from Post p where p.writer.uId =:uId ORDER BY p.regDate DESC")
    List<Post> findPostsByUIdAtDate(String uId);

    @Query("select p.pid from Post p where p.writer.uId =:uId")
    String findByUIdForPId(@Param("uId") String uId);

    @Query("select p.writer from Post p where p.pid =:pid")
    Optional<UserBy> findPost(Long pid);

    @Query("select count(p) from Post p where p.category.community.cId =:cId")
    Long findPostCountFromCommunity(@Param("cId") Long cId);

//    @Modifying
//    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.pid = :pid")
//    void incrementViewCount(@Param("pid") Long pid);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE post SET view_count = view_count + 1 WHERE pid = :pid", nativeQuery = true)
    void incrementViewCount(@Param("pid") Long pid);


    // === 커뮤니티 게시판: 게시글 조회 ===
    // 검색 조건 없을 때
    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid AND p.visibility = 'PUBLIC' ORDER BY p.regDate DESC")
    Page<Post> findByCommunityIdPaged(@Param("cid") Long cid, Pageable pageable);

    // 카테고리 있을 때
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND p.category.caName = :category ORDER BY p.regDate DESC")
    Page<Post> findByCommunityAndCategoryNamePaged(@Param("community") Community community,
                                                   @Param("category") String category,
                                                   Pageable pageable);

    // 검색 전용
    // 🔍 제목만 검색
    @Query("SELECT p FROM Post p " +
            "WHERE p.category.community = :community " +
            "AND p.title LIKE %:keyword% " +
            "AND p.visibility = 'PUBLIC'")
    Page<Post> findPublicByCommunityAndTitleContaining(
            @Param("community") Community community,
            @Param("keyword") String keyword,
            Pageable pageable);

//    Page<Post> findByCategory_CommunityAndTitleContaining(Community community, String keyword, Pageable pageable);

    // 🔍 작성자 검색 (커스텀 쿼리)
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND p.writer.uName LIKE %:keyword%")
    Page<Post> findByCommunityAndWriterNameContaining(@Param("community") Community community,
                                                      @Param("keyword") String keyword,
                                                      Pageable pageable);

    // 🔍 제목 + 본문 통합 검색
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> findByCommunityAndTitleOrContentContaining(@Param("community") Community community,
                                                          @Param("keyword") String keyword,
                                                          Pageable pageable);

    // 🔍 제목 + 카테고리 필터
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND p.category.caName = :category AND p.title LIKE %:keyword%")
    Page<Post> findByCommunityAndCategoryNameAndTitleContaining(@Param("community") Community community,
                                                                @Param("category") String category,
                                                                @Param("keyword") String keyword,
                                                                Pageable pageable);

    // 🔍 작성자 + 카테고리 필터
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND p.category.caName = :category AND p.writer.uName LIKE %:keyword%")
    Page<Post> findByCommunityAndCategoryNameAndWriterNameContaining(@Param("community") Community community,
                                                                     @Param("category") String category,
                                                                     @Param("keyword") String keyword,
                                                                     Pageable pageable);

    // 🔍 제목 + 본문 통합 + 카테고리 필터
    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.visibility = 'PUBLIC' AND p.category.caName = :category AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%)")
    Page<Post> findByCommunityAndCategoryNameAndTitleOrContentContaining(@Param("community") Community community,
                                                                         @Param("category") String category,
                                                                         @Param("keyword") String keyword,
                                                                         Pageable pageable);


    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.pinned = true ORDER BY p.modDate DESC")
    List<Post> findByCommunityAndIsPinnedTrue(@Param("community") Community community);

    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.important = true")
    Optional<Post> findByCommunityAndIsImportantTrue(@Param("community") Community community);

    @Query("""
                SELECT p.category.community.cId, COUNT(p)
                FROM Post p
                GROUP BY p.category.community.cId
            """)
    List<Object[]> getPostCountsGroupedByCommunity();

    // read 페이지 최적화 쿼리
    @Query("""
                select p
                from Post p
                join fetch p.category c
                join fetch c.community cm
                join fetch cm.game g
                join fetch p.writer w
                where p.pid = :pid
            """)
    Optional<Post> findDetailByPid(@Param("pid") Long pid);

    // 카테고리 삭제 > 해당 카테고리 게시글 삭제 (소프트)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                UPDATE Post p
                   SET p.visibility = :visibility,
                       p.deleteDueAt  = :deleteDueAt
                 WHERE p.category.caId IN :caIds
            """)
    int updateVisibilityByCategoryIds(@Param("caIds") List<Long> caIds,
                                      @Param("visibility") Visibility visibility,
                                      @Param("deleteDueAt") LocalDateTime deleteDueAt);

    // 카테고리 복원 시: 해당 카테고리의 게시글이 DELETED 상태라면 PUBLIC으로, 삭제예정시간은 초기화
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Post p
               SET p.visibility = :toVisibility,
                   p.deleteDueAt = :deleteDueAt
             WHERE p.category.caId = :caId
               AND p.visibility = :fromVisibility
            """)
    int updateVisibilityAndDeleteDueAtByCategory(@Param("caId") Long caId,
                                                 @Param("fromVisibility") Visibility fromVisibility,
                                                 @Param("toVisibility") Visibility toVisibility,
                                                 @Param("deleteDueAt") LocalDateTime deleteDueAt);

    // === 물리 삭제용 메서드 ===
    @Query("""
                SELECT p.pid FROM Post p
                WHERE p.visibility = org.zerock.b01.domain.Visibility.DELETED
                  AND p.deleteDueAt IS NOT NULL
                  AND p.deleteDueAt <= :now
                ORDER BY p.pid ASC
            """)
    List<Long> findDeletablePostIds(@Param("now") LocalDateTime now, Pageable limit);

    // 의존 데이터 정리 (댓글 추천 → 댓글 → 좋아요 → 신고 → 이미지(Orphan) 순)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
                DELETE FROM CommentRecommend cr
                WHERE cr.comment.coId IN (
                  SELECT c.coId FROM Comment c WHERE c.post.pid IN :postIds
                )
            """)
    int deleteCommentRecommendsByPostIds(@Param("postIds") List<Long> postIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Comment c WHERE c.post.pid IN :postIds")
    int deleteCommentsByPostIds(@Param("postIds") List<Long> postIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM PostLike pl WHERE pl.post.pid IN :postIds")
    int deleteLikesByPostIds(@Param("postIds") List<Long> postIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM PostReport pr WHERE pr.post.pid IN :postIds")
    int deleteReportsByPostIds(@Param("postIds") List<Long> postIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
                DELETE FROM PostImage pi
                WHERE pi.post.pid IN :postIds
            """)
    int deleteImagesByPostIds(@Param("postIds") List<Long> postIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Post p WHERE p.pid IN :postIds")
    int deletePostsByIds(@Param("postIds") List<Long> postIds);

    // 특정 카테고리에 속한 PENDING_RESTORE 게시글
    @Modifying
    @Query("UPDATE Post p SET p.visibility = 'PUBLIC' WHERE p.category.caId IN :caIds AND p.visibility = 'PENDING_RESTORE'")
    void restorePostsByCategoryIds(@Param("caIds") List<Long> caIds);
}
