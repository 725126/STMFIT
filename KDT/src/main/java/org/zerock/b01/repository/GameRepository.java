package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Game;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, String> {
    boolean existsByName(String name);

    @Query("SELECT g FROM Game g WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :yearMonth")
    List<Game> findByCurrentMonth(@Param("yearMonth") String yearMonth);
}
