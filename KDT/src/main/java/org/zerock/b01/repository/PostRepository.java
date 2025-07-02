package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {
    @Query("select p from Post p where p.writer.uId =:uId")
    List<Post> findByUIdForPost(String uId);

    @Query("select p.pid from Post p where p.writer.uId =:uId")
    String findByUIdForPId(String uId);
}
