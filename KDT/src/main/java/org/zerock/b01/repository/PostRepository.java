package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;

import java.util.List;
import java.util.Optional;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("select p from Post p where p.writer.uId =:uId")
    List<Post> findByUIdForPost(String uId);

    @Query("select p.pid from Post p where p.writer.uId =:uId")
    String findByUIdForPId(String uId);

    @Query("select count(p) from Post p where p.category.community.cId =:cId")
    Long findPostCountFromCommunity(@Param("cId") Long cId);
    
    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid ORDER BY p.regDate DESC")
    Page<Post> findByCommunityIdPaged(@Param("cid") Long cid, Pageable pageable);

    @Modifying
    @Query("UPDATE Post p SET p.viewCount = p.viewCount + 1 WHERE p.pid = :pid")
    void incrementViewCount(@Param("pid") Long pid);

    @Query("SELECT p FROM Post p WHERE p.category.community = :community AND p.category.caName = :category ORDER BY p.regDate DESC")
    Page<Post> findByCommunityAndCategoryNamePaged(@Param("community") Community community,
                                                   @Param("category") String category,
                                                   Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid AND p.title LIKE %:keyword%")
    Page<Post> searchByCommunityIdAndKeyword(@Param("cid") Long cid, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid AND p.title LIKE %:keyword% AND p.category.caName = :category")
    Page<Post> searchByCommunityIdAndKeywordAndCategory(@Param("cid") Long cid,
                                                        @Param("keyword") String keyword,
                                                        @Param("category") String category,
                                                        Pageable pageable);

}
