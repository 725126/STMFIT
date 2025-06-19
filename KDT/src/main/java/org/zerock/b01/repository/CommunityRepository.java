package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;

public interface CommunityRepository extends JpaRepository<Community, Long> {
    boolean existsByGame(Game game); // 중복 커뮤니티 방지
}
