package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Developer;

import java.util.Optional;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    @Query("select d from Developer d where d.name = :name")
    Optional<Developer> findByName(@Param("name") String name);
}
