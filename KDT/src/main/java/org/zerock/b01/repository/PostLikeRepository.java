package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostLike;
import org.zerock.b01.domain.UserBy;

import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByUserAndPost(UserBy user, Post post);

    long countByPost(Post post);

    Optional<PostLike> findByUserAndPost(UserBy user, Post post);
}
