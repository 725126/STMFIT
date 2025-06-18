package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Game;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, String> {
    boolean existsByName(String name);

    // 출시일 기준으로 월별 조회 + 태그(장르) 조건
    @Query("SELECT g FROM Game g JOIN g.tags t WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :month AND t.tagId IN :tags")
    List<Game> findByMonthAndTags(@Param("month") String month, @Param("tags") List<String> tags);

    // 태그 조건 없이 월별 조회
    @Query("SELECT g FROM Game g WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :month")
    List<Game> findByMonth(@Param("month") String month);

    @Query("SELECT g FROM Game g WHERE FUNCTION('YEAR', g.releaseDateUse) = :year AND FUNCTION('MONTH', g.releaseDateUse) = :month")
    List<Game> findByCurrentMonth(@Param("year") int year, @Param("month") int month);
}
