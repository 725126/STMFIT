package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.zerock.b01.domain.CommunityBlock;
import org.zerock.b01.domain.PostReport;

public interface CommunityBlockRepository extends JpaRepository<CommunityBlock, Long> {
    @Query("SELECT cb FROM CommunityBlock cb " +
            "JOIN FETCH cb.community c " +
            "ORDER BY cb.cbId DESC")
    Page<CommunityBlock> findAllCommunity(Pageable pageable);
}
