package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Post;

import java.util.List;
import java.util.Optional;

public interface CommunityRepository extends JpaRepository<Community, Long> {
    boolean existsByGame(Game game); // 중복 커뮤니티 방지
    Optional<Community> findByGame(Game game);
    Optional<Community> findByGame_Appid(String appid);

    @Query("SELECT c FROM Community c WHERE c.creator.uId = :userId")
    List<Community> findByManager(@Param("userId") String userId);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Community c WHERE c.game.appid = :appId")
    Boolean communityCheck(@Param("appId") String appId);
}
