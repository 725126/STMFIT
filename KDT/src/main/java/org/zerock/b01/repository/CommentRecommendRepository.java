package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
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

}
