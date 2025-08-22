package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.UserBy;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CommunityUserRepository extends JpaRepository<CommunityUser, Long> {
    boolean existsByCommunityAndUser(Community community, UserBy user);

    void deleteByCommunityAndUser(Community community, UserBy user);

    List<CommunityUser> findAllByCommunity(Community community);

    Optional<CommunityUser> findByCommunityAndUser(Community community, UserBy user);

    // 필요 타입의 유저만 뽑기
    List<CommunityUser> findByCommunityAndType(Community community, CommunityUserType type);

    long countByCommunityAndType(Community community, CommunityUserType type);

    @Query("""
                SELECT cu FROM CommunityUser cu
                WHERE cu.community = :community
                  AND cu.type = :userType
                  AND (
                       :keyword IS NULL OR :keyword = ''
                       OR cu.user.uName LIKE %:keyword% OR cu.user.uEmail LIKE %:keyword%
                  )
            """)
    Page<CommunityUser> findBlockedUsersPaged(
            @Param("community") Community community,
            @Param("keyword") String keyword,
            @Param("userType") CommunityUserType userType,
            Pageable pageable);


    // 차단된 유저 ID만 모으기
    @Query("SELECT cu.user.uId FROM CommunityUser cu WHERE cu.community = :community AND cu.type = 'BLOCKED'")
    Set<String> findBlockedUserIdsByCommunity(@Param("community") Community community);

    @Query("select c from Community c where c.creator.uId =:uId")
    List<Community> findCommunityByCreator(@Param("uId") String uId);

    @Query("SELECT cu.user.uId FROM CommunityUser cu WHERE cu.community.cId = :cId AND cu.type = 'MANAGER'")
    String findCommunityManager(@Param("cId") Long cId);

    @Query("SELECT cu FROM CommunityUser cu WHERE cu.community.cId = :cId AND cu.type = 'MANAGER'")
    Optional<CommunityUser> findManager(@Param("cId") Long cId);

    @Query("SELECT cu FROM CommunityUser cu WHERE cu.community.cId = :cId and cu.type = 'SUB_MANAGER'")
    List<CommunityUser> findCommunityManagers(@Param("cId") Long cId);

    @Query("SELECT cu FROM CommunityUser cu WHERE cu.community.cId = :cId and cu.type = 'SUB_MANAGER' and cu.user.uId = :subId")
    Optional<CommunityUser> findCommunityUser(@Param("cId") Long cId, @Param("subId") String subId);

    // 운영 커뮤니티 수 제한 : 유저별 역할 카운트
    @Query("""
           SELECT COUNT(cu)
           FROM CommunityUser cu
           WHERE cu.user.uId = :userId
             AND cu.type = :type
           """)
    long countByUserIdAndType(@Param("userId") String userId,
                              @Param("type") CommunityUserType type);
}
