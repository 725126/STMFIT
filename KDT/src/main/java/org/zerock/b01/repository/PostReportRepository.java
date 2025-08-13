package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.*;

import java.time.LocalDateTime;
import java.util.List;

public interface PostReportRepository extends JpaRepository<PostReport, Long> {
    // 중복 신고 방지용
    boolean existsByPostAndReporter(Post post, UserBy reporter);

    @Query("SELECT r FROM PostReport r " +
            "JOIN FETCH r.post p " +
            "JOIN FETCH r.reporter u " +
            "ORDER BY r.prId DESC")
    Page<PostReport> findAllWithPostAndUser(Pageable pageable);

    @Query("""
           SELECT r FROM PostReport r
           JOIN FETCH r.post p
           JOIN FETCH p.writer w
           JOIN FETCH r.reporter u
           ORDER BY r.prId DESC
           """)
    List<PostReport> findAllWithPostAndUser();

    @Query("""
        SELECT r
        FROM PostReport r
        JOIN FETCH r.post p
        JOIN FETCH p.writer w
        JOIN FETCH r.reporter u
        WHERE (:status IS NULL OR r.status = :status)
          AND (:keyword IS NULL OR p.title LIKE %:keyword% OR w.uName LIKE %:keyword%)
        ORDER BY r.regDate DESC
    """)
    Page<PostReport> findByFilterPaged(
            @Param("status") ReportStatus status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    ///
    @EntityGraph(attributePaths = {"post", "post.writer", "reporter"})
    @Query("""
        SELECT r FROM PostReport r
        WHERE (:status IS NULL OR r.status = :status)
          AND (:reason IS NULL OR r.reason = :reason)
          AND (
               :keyword IS NULL OR
               LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
        """)
    Page<PostReport> search(
            @Param("status") ReportStatus status,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            Pageable pageable
    );

    @Query("""
        SELECT r.status, COUNT(r) FROM PostReport r
        WHERE (:reason IS NULL OR r.reason = :reason)
          AND (
               :keyword IS NULL OR
               LOWER(r.post.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
        GROUP BY r.status
    """)
    List<Object[]> countByStatus(
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne
    );

    @Query("""
        SELECT COUNT(r) FROM PostReport r
        WHERE (:reason IS NULL OR r.reason = :reason)
          AND (
               :keyword IS NULL OR
               LOWER(r.post.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%'))
          )
          AND r.regDate >= :todayStart AND r.regDate < :todayEnd
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
    """)
    long countToday(
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            @Param("todayStart") LocalDateTime todayStart,
            @Param("todayEnd") LocalDateTime todayEnd
    );
}
