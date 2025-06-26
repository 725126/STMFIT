package org.zerock.b01.repository;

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
}
