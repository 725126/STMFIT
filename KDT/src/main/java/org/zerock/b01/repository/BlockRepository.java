package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Block;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.UserBy;

import java.util.List;

public interface BlockRepository extends JpaRepository<Block, Long> {
    boolean existsByCommunityAndUser(Community community, UserBy user);

    void deleteByCommunityAndUser(Community community, UserBy user);

    List<Block> findAllByCommunity(Community community);

    @Query("""
                SELECT b FROM Block b
                WHERE b.community = :community
                AND (:keyword IS NULL OR
                     LOWER(b.user.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                     LOWER(b.user.uEmail) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Block> findByCommunityAndKeyword(
            @Param("community") Community community,
            @Param("keyword") String keyword,
            Pageable pageable
    );

}
