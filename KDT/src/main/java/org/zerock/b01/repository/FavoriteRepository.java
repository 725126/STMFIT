package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Favorite;
import org.zerock.b01.domain.UserBy;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    boolean existsByUserAndCommunity(UserBy user, Community community);

    Optional<Favorite> findByUserAndCommunity(UserBy user, Community community);

    List<Favorite> findByCommunity(Community community);

    List<Favorite> findByUser(UserBy user);

    @Query("SELECT f.community FROM Favorite f WHERE f.user.uId = :userId")
    List<Community> findFavoriteCommunities(@Param("userId") String userId);

    @Query("SELECT f.community.cId, COUNT(f) FROM Favorite f GROUP BY f.community.cId")
    List<Object[]> getFavoriteCountsGroupedByCommunity();

    @Query("SELECT f FROM Favorite f " +
            "WHERE f.community = :community " +
            "AND f.user.uId NOT IN (" +
            "SELECT b.user.uId FROM Block b WHERE b.community = :community)")
    List<Favorite> findByCommunityExcludingBlocked(@Param("community") Community community);

    @Query("""
                SELECT f FROM Favorite f 
                WHERE f.community = :community
                AND (:keyword IS NULL OR 
                     LOWER(f.user.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR 
                     LOWER(f.user.uEmail) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Favorite> findByCommunityWithSearch(
            @Param("community") Community community,
            @Param("keyword") String keyword,
            Pageable pageable
    );

}
