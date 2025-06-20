package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;

import java.util.Optional;

public interface CommunityRepository extends JpaRepository<Community, Long> {
    boolean existsByGame(Game game); // 중복 커뮤니티 방지
    Optional<Community> findByGame(Game game);
    Optional<Community> findByGame_Appid(String appid);
}
