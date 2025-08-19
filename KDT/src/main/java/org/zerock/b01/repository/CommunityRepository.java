package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.*;

import java.util.List;
import java.util.Optional;

public interface CommunityRepository extends JpaRepository<Community, Long> {
    boolean existsByGame(Game game); // 중복 커뮤니티 방지

    Optional<Community> findByGame(Game game);

    Optional<Community> findByGame_Appid(String appid);

    @Query("""
                SELECT cu.community
                FROM CommunityUser cu
                WHERE cu.user.uId = :uid AND cu.type IN ('MANAGER', 'SUB_MANAGER')
            """)
    List<Community> findByOperator(@Param("uid") String uid);

    @EntityGraph(attributePaths = "game")
    @Query("SELECT c FROM Community c ORDER BY c.cId DESC")
    Page<Community> findAllCommunity(Pageable pageable);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Community c WHERE c.game.appid = :appId")
    Boolean communityCheck(@Param("appId") String appId);

    @Query("""
    SELECT c
    FROM Community c
    JOIN FETCH c.creator
    JOIN FETCH c.game
    WHERE c.name LIKE %:query%
       OR c.game.name LIKE %:query%
""")
    List<Community> findCommunitiesBySearch(@Param("query") String query);

    @Query("SELECT c FROM Community c " +
            "JOIN FETCH c.game p " +
            "JOIN FETCH c.creator u " +
            "WHERE c.name LIKE :keyword " +
            "OR c.game.name LIKE :keyword " +
            "ORDER BY c.cId DESC")
    Page<Community> findCommunity(Pageable pageable, @Param("keyword") String keyword);

    @Query("select c from Community c where c.cId = :cId")
    Optional<Community> findCommunityByCId(@Param("cId") Long cId);
}
