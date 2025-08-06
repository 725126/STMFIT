package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.zerock.b01.domain.PointRank;
import org.zerock.b01.domain.UserBy;

import java.util.Optional;

public interface PointRankRepository extends JpaRepository<PointRank, String> {

    @Query("select p from PointRank p where p.userBy.uId =:uId")
    Optional<PointRank> findByUId(String uId);
}
