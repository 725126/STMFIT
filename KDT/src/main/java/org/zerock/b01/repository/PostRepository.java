package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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
    // @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid ORDER BY p.modDate DESC")
    // List<Post> findByCommunityId(@Param("cid") Long cid);

    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid ORDER BY p.modDate DESC")

    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid ORDER BY p.regDate DESC")
    List<Post> findByCommunityId(@Param("cid") Long cid);

    @Query("select count(p) from Post p where p.category.community.cId =:cId")
    Long findPostCountFromCommunity(@Param("cId") Long cId);
    
    @Query("SELECT p FROM Post p WHERE p.category.community.cId = :cid ORDER BY p.regDate DESC")
    Page<Post> findByCommunityIdPaged(@Param("cid") Long cid, Pageable pageable);
}
