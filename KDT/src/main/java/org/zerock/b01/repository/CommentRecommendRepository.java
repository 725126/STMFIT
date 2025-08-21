package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Comment;
import org.zerock.b01.domain.CommentRecommend;
import org.zerock.b01.domain.UserBy;

import java.util.List;
import java.util.Optional;

public interface CommentRecommendRepository extends JpaRepository<CommentRecommend, Long> {
    boolean existsByCommentAndUser(Comment comment, UserBy user);
    void deleteByCommentAndUser(Comment comment, UserBy user);
    Optional<CommentRecommend> findByCommentAndUser(Comment comment, UserBy user);
    List<CommentRecommend> findByUserAndComment_CoIdIn(UserBy user, List<Long> commentIds);

    // 게시글 삭제 : 하위 연관 엔터티(댓글 추천) 삭제
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        DELETE FROM CommentRecommend cr
        WHERE cr.comment.coId IN (
            SELECT c.coId FROM Comment c WHERE c.post.pid = :pid
        )
    """)
    int deleteByPostPid(@Param("pid") Long pid);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM CommentRecommend cr WHERE cr.comment = :comment")
    void deleteByComment(@Param("comment") Comment comment);
}
