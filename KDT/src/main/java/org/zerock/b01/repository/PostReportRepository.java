package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface PostReportRepository extends JpaRepository<PostReport, Long> {
    // 중복 신고 방지용
    boolean existsByPostAndReporter(Post post, UserBy reporter);

//    @Query("SELECT r FROM PostReport r " +
//            "JOIN FETCH r.post p " +
//            "JOIN FETCH r.reporter u " +
//            "ORDER BY r.prId DESC")
//    Page<PostReport> findAllWithPostAndUser(Pageable pageable);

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

    // 기존 검색 (신고 목록 페이지)
//    @EntityGraph(attributePaths = {"post", "post.writer", "reporter"})
//    @Query("""
//        SELECT r FROM PostReport r
//        WHERE (:status IS NULL OR r.status = :status)
//          AND (:reason IS NULL OR r.reason = :reason)
//          AND (
//               :keyword IS NULL OR
//               LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
//               LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
//               LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%'))
//          )
//          AND (:from IS NULL OR r.regDate >= :from)
//          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
//        """)
//    Page<PostReport> search(
//            @Param("status") ReportStatus status,
//            @Param("reason") ReportReason reason,
//            @Param("keyword") String keyword,
//            @Param("from") LocalDateTime from,
//            @Param("toPlusOne") LocalDateTime toPlusOne,
//            Pageable pageable
//    );

    // 현재 페이지에 등장한 작성자들만 대상으로, 동일 필터를 적용해 누적/인정(삭제됨) 수를 한 번에 집계
    @Query("""
        SELECT w.uId,
               COUNT(r),
               SUM(CASE WHEN r.status = org.zerock.b01.domain.ReportStatus.DELETED THEN 1 ELSE 0 END)
        FROM PostReport r
        JOIN r.post p
        JOIN p.writer w
        WHERE w.uId IN :writerIds
        GROUP BY w.uId
    """)
    List<Object[]> aggregateCountsByWriter(
            @Param("writerIds") Collection<String> writerIds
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
                       LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                       CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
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

    // === 신고 목록 페이지 집계 ===
    // 상태별 카운트 (필터: reason/keyword/기간만 반영, status는 제외)
    @Query("""
        SELECT COALESCE(r.status, org.zerock.b01.domain.ReportStatus.PENDING), COUNT(r)
        FROM PostReport r
        WHERE (:reason IS NULL OR r.reason = :reason)
          AND ( :keyword IS NULL OR
                LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
              )
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
          AND r.post.category.community.cId = :cid
        GROUP BY COALESCE(r.status, org.zerock.b01.domain.ReportStatus.PENDING)
   """)
    List<Object[]> countByStatusForSummary(
            @Param("cid") Long cid,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne
    );

    // 전체 개수 (필터 반영, status 제외)
    @Query("""
        SELECT COUNT(r)
        FROM PostReport r
        WHERE (:reason IS NULL OR r.reason = :reason)
          AND ( :keyword IS NULL OR
                LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
              )
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
          AND r.post.category.community.cId = :cid
    """)
    long countAllForSummary(
            @Param("cid") Long cid,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne
    );

    // 오늘 접수 개수 (필터 반영 + 오늘 범위)
    @Query("""
        SELECT COUNT(r)
        FROM PostReport r
        WHERE (:reason IS NULL OR r.reason = :reason)
          AND ( :keyword IS NULL OR
                LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(r.post.writer.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
              )
          AND r.regDate >= :todayStart AND r.regDate < :todayEnd
          AND (:from IS NULL OR r.regDate >= :from)
          AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
          AND r.post.category.community.cId = :cid
    """)
    long countTodayForSummary(
            @Param("cid") Long cid,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            @Param("todayStart") LocalDateTime todayStart,
            @Param("todayEnd") LocalDateTime todayEnd
    );

    // === 신고 누적 순 정렬을 위한 ===
    // 기존 검색 (페이지 + 동적 필터) — 최신/오래된 순에서 계속 사용
    @EntityGraph(attributePaths = {"post", "post.writer", "reporter"})
    @Query("""
  SELECT r FROM PostReport r
  JOIN r.post p
  JOIN p.writer w
  WHERE (:status IS NULL OR r.status = :status)
    AND (:reason IS NULL OR r.reason = :reason)
    AND ( :keyword IS NULL OR
          LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          LOWER(w.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
        )
    AND (:from IS NULL OR r.regDate >= :from)
    AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
    AND r.post.category.community.cId = :cid
""")
    Page<PostReport> search(
            @Param("cid") Long cid,
            @Param("status") ReportStatus status,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            Pageable pageable
    );

    // ✅ 누적 신고 많은 순 (피신고자 평생 누적)
    // 작성자별 전체 신고 건수로 정렬
    @EntityGraph(attributePaths = {"post", "post.writer", "reporter"})
    @Query("""
  SELECT r FROM PostReport r
  JOIN r.post p
  JOIN p.writer w
  WHERE (:status IS NULL OR r.status = :status)
    AND (:reason IS NULL OR r.reason = :reason)
    AND ( :keyword IS NULL OR
          LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          LOWER(w.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
          CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
        )
    AND (:from IS NULL OR r.regDate >= :from)
    AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
    AND r.post.category.community.cId = :cid
  ORDER BY (
      SELECT COUNT(r2)
      FROM PostReport r2
      JOIN r2.post p2
      JOIN p2.writer w2
      WHERE w2.uId = w.uId
  ) DESC,
  r.regDate DESC
""")
    Page<PostReport> searchOrderByWriterTotal(
            @Param("cid") Long cid,
            @Param("status") ReportStatus status,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            Pageable pageable
    );

    // ✅ 신고 ‘동의(=DELETED)’ 많은 순 (피신고자 평생 인정 수)
    @EntityGraph(attributePaths = {"post", "post.writer", "reporter"})
    @Query("""
              SELECT r FROM PostReport r
              JOIN r.post p
              JOIN p.writer w
              WHERE (:status IS NULL OR r.status = :status)
                AND (:reason IS NULL OR r.reason = :reason)
                AND ( :keyword IS NULL OR
                      LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                      LOWER(r.reporter.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                      LOWER(w.uName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                      CAST(r.post.pid AS string) LIKE CONCAT('%', :keyword, '%')
                    )
                AND (:from IS NULL OR r.regDate >= :from)
                AND (:toPlusOne IS NULL OR r.regDate < :toPlusOne)
                AND r.post.category.community.cId = :cid
              ORDER BY (
                  SELECT COUNT(r3)
                  FROM PostReport r3
                  JOIN r3.post p3
                  JOIN p3.writer w3
                  WHERE w3.uId = w.uId
                    AND r3.status = org.zerock.b01.domain.ReportStatus.DELETED
              ) DESC,
              r.regDate DESC
            """)
    Page<PostReport> searchOrderByWriterApproved(
            @Param("cid") Long cid,
            @Param("status") ReportStatus status,
            @Param("reason") ReportReason reason,
            @Param("keyword") String keyword,
            @Param("from") LocalDateTime from,
            @Param("toPlusOne") LocalDateTime toPlusOne,
            Pageable pageable
    );

    @Query("""
           select case when count(pr) > 0 then true else false end
           from PostReport pr
           where pr.post = :post
             and pr.status in :statuses
           """)
    boolean existsByPostAndStatusIn(@Param("post") Post post,
                                    @Param("statuses") Collection<ReportStatus> statuses);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE PostReport pr
           SET pr.status = :status,
               pr.admin = :admin,
               pr.adminMemo = :memo
         WHERE pr.post = :post
    """)
    int updateAllByPost(@Param("post") Post post,
                        @Param("status") ReportStatus status,
                        @Param("admin") UserBy admin,
                        @Param("memo") String memo);

    List<PostReport> findByPost(Post post);

    // 1) 누적 신고수(전체) - Post 엔티티로
    long countByPost(Post post);

    // 게시글 삭제 : 하위 연관 엔터티(게시글 신고) 삭제
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM PostReport r WHERE r.post.pid = :pid")
    int deleteByPostPid(@Param("pid") Long pid);
}
