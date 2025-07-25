package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostLike;
import org.zerock.b01.domain.UserBy;

import java.util.List;
import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByUserAndPost(UserBy user, Post post);

    long countByPost(Post post);

    Optional<PostLike> findByUserAndPost(UserBy user, Post post);

    @Query("select pl.post from PostLike pl where pl.user.uId = :uId")
    List<Post> findLikePosts(@Param("uId") String uId);

    String user(UserBy user);
    @Query("""
                SELECT pr.post.pid, COUNT(pr)
                FROM PostLike pr
                WHERE pr.post.pid IN :postIds
                GROUP BY pr.post.pid
            """)
    List<Object[]> countByPostIds(@Param("postIds") List<Long> postIds);

}
