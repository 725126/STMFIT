package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Comment;
import org.zerock.b01.dto.CommentDTO;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c WHERE c.post.pid = :pid AND c.hidden = false")
    Page<Comment> findPagedByPostId(@Param("pid") Long pid, Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.user.uId =:uId AND c.hidden = false ORDER BY c.regDate ASC")
    List<Comment> findCommentByUId(@Param("uId") String uId);

    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.pid = :postId AND c.hidden = false")
    int findCommentCountByPostId(@Param("postId") Long postId);

    @Query("SELECT c FROM Comment c WHERE c.post.pid = :pid AND c.hidden = false ORDER BY c.regDate DESC ")
    Page<Comment> findPagedByPostIdDesc(@Param("pid") Long postId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.pid = :postId AND c.hidden = false")
    int countVisibleByPostId(@Param("postId") Long postId);

    @Query("SELECT c.post.pid, COUNT(c) FROM Comment c WHERE c.post.pid IN :postIds GROUP BY c.post.pid")
    List<Object[]> countByPostIds(@Param("postIds") List<Long> postIds);

    // 게시글 삭제 : 하위 연관 엔터티(댓글) 삭제
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Comment c WHERE c.post.pid = :pid")
    int deleteByPostPid(@Param("pid") Long pid);
}
