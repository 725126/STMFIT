package org.zerock.b01.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Game;
import org.zerock.b01.service.AllSearch;

import java.util.List;

public interface GameRepository extends JpaRepository<Game, String>, AllSearch {
    boolean existsByName(String name);

    @Query("Select g.appid from Game g")
    List<String> findAllAppIds();

    @Query("Select g from Game g where g.appid = :appId")
    Game findGameByAppId(@Param("appId") String appId);

    @Query("SELECT g FROM Game g WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :yearMonth")
    List<Game> findByCurrentYearMonth(@Param("yearMonth") String yearMonth);

    @Query("""
            SELECT g FROM Game g 
            WHERE FUNCTION('STR_TO_DATE', g.releaseDate, '%Y-%m-%d') BETWEEN :startDate AND :endDate 
            AND g.rating IN ('압도적으로 긍정적', '매우 긍정적', '긍정적', '대체로 긍정적') 
            ORDER BY
            CASE g.rating
            WHEN '압도적으로 긍정적' THEN 1
            WHEN '매우 긍정적' THEN 2
            WHEN '긍정적' THEN 3
            WHEN '대체로 긍정적' THEN 4
            ELSE 5
            END
            """)
    List<Game> findGamesBetween(@Param("startDate") String startDate,
                                @Param("endDate") String endDate);

    @Query("SELECT g FROM Game g WHERE g.rating IN ('압도적으로 긍정적', '매우 긍정적') AND g.name NOT LIKE :excludeName")
    List<Game> findGamesByRating(@Param("excludeName") String excludeName);

    @Query("SELECT DISTINCT g FROM Game g JOIN g.tags t WHERE g.rating IN ('압도적으로 긍정적', '매우 긍정적') AND t.tagId IN :tags")
    List<Game> findGamesByGenreWithRating(@Param("tags") List<String> tags);

    @Query("""
                SELECT DISTINCT g FROM Game g
                JOIN g.tags t
                WHERE g.rating IN (
                    '압도적으로 긍정적', '매우 긍정적', '긍정적', '대체로 긍정적', 
                    '복합적', '대체로 부정적', '부정적', '매우 부정적', '압도적으로 부정적'
                )
                AND (:tags IS NULL OR t.tagId IN :tags)
                ORDER BY 
                  CASE g.rating
                    WHEN '압도적으로 긍정적' THEN 1
                    WHEN '매우 긍정적' THEN 2
                    WHEN '긍정적' THEN 3
                    WHEN '대체로 긍정적' THEN 4
                    WHEN '복합적' THEN 5
                    WHEN '대체로 부정적' THEN 6
                    WHEN '부정적' THEN 7
                    WHEN '매우 부정적' THEN 8
                    WHEN '압도적으로 부정적' THEN 9
                    ELSE 10
                  END
            """)
    List<Game> findGamesByGenreWithRatingAll(@Param("tags") List<String> tags);

    // 출시일 기준으로 월별 조회 + 태그(장르) 조건
    @Query("SELECT DISTINCT g FROM Game g JOIN g.tags t WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :yearMonth AND t.tagId IN :tags")
    List<Game> findByYearMonthAndTags(@Param("yearMonth") String yearMonth, @Param("tags") List<String> tags);

    // 태그 조건 없이 월별 조회
    @Query("SELECT g FROM Game g WHERE FUNCTION('DATE_FORMAT', g.releaseDate, '%Y-%m') = :yearMonth")
    List<Game> findByYearMonth(@Param("yearMonth") String yearMonth);

    // name LIKE %query% 구조. 최대 10개 정렬 반환
    @Query("""
            SELECT g FROM Game g
            WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%'))
            AND g.appid NOT IN (SELECT c.game.appid FROM Community c)
            ORDER BY g.name ASC
            """)
    List<Game> searchUnregisteredGames(@Param("query") String query, Pageable pageable);

    // name LIKE %query% 구조. 최대 10개 정렬 반환
    @Query("""
            SELECT g FROM Game g
            WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY g.name ASC
            """)
    List<Game> searchAllGames(@Param("query") String query, Pageable pageable);


    // name LIKE %query% 구조. 최대 10개 정렬 반환
    @Query("""
            SELECT g FROM Game g
            WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%'))
            AND g.appid NOT IN (SELECT c.game.appid FROM Community c)
            ORDER BY g.name ASC
            """)
    List<Game> searchRegisteredGames(@Param("query") String query);
}
