package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.dto.ReportSummaryDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.PostReportRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.ReportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    private static final Logger log = LogManager.getLogger(ReportServiceImpl.class);
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final PostReportRepository postReportRepository;
    private final CommunityRepository communityRepository;

    @Override
    public void reportPost(PostReportDTO dto, String userId) {
        Post post = postRepository.findById(dto.getPid())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));

        UserBy reporter = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저 정보 없음"));

        if (dto.getDescription() != null && dto.getDescription().length() > 200) {
            throw new IllegalArgumentException("설명은 최대 200자까지 입력 가능합니다.");
        }

        if (postReportRepository.existsByPostAndReporter(post, reporter)) {
            throw new IllegalStateException("이미 신고한 게시글입니다.");
        }

        ReportReason reason;
        try {
            reason = dto.toReasonEnum();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("신고 사유가 유효하지 않습니다.");
        }

        PostReport report = PostReport.builder()
                .post(post)
                .reporter(reporter)
                .reason(reason)
                .status(ReportStatus.PENDING)
                .description(dto.getDescription())
                .build();

        postReportRepository.save(report);
    }

//    public Page<PostReportDTO> getReportList(int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by("prId").descending());
//
//        return postReportRepository.findAllWithPostAndUser(pageable)
//                .map(PostReportDTO::fromEntity); // DTO 변환
//    }

    // 신고 목록 페이지에 뿌릴 정보 가져오기
//    @Override
//    public List<PostReportDTO> getAllReports() {
//        return postReportRepository.findAll().stream()
//                .map(PostReportDTO::fromEntity)
//                .collect(Collectors.toList());
//    }
    // 신고 목록 페이지에 뿌릴 정보 가져오기
    @Override
    public Page<CommunityDTO> getReportCommunityList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cId").descending());
        String keyword = "%" + query + "%";
        return communityRepository.findCommunity(pageable, keyword)
                .map(CommunityDTO::fromEntity); // DTO 변환
    }

    @Override
    @Transactional
    public List<PostReportDTO> getAllReports() {
        // 1) fetch join으로 전부 로드 (작성자/신고자까지)
        List<PostReport> reports = postReportRepository.findAllWithPostAndUser();

        // 2) 작성자별 누적 신고 수
        Map<String, Long> totalByWriter = reports.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getPost().getWriter().getUId(),
                        Collectors.counting()
                ));

        // 3) 작성자별 '인정(삭제됨)' 처리 수
        Map<String, Long> approvedByWriter = reports.stream()
                .filter(r -> r.getStatus() == ReportStatus.DELETED)
                .collect(Collectors.groupingBy(
                        r -> r.getPost().getWriter().getUId(),
                        Collectors.counting()
                ));

        // 4) DTO 매핑 시 집계 주입
        return reports.stream()
                .map(r -> {
                    String writerId = r.getPost().getWriter().getUId();
                    long total = totalByWriter.getOrDefault(writerId, 0L);
                    long approved = approvedByWriter.getOrDefault(writerId, 0L);
                    return PostReportDTO.fromEntityWithCounts(r, total, approved);
                })
                .collect(Collectors.toList());
    }


    @Override
    public PostReportDTO getReportDetail(Long prId) {
        PostReport report = postReportRepository.findById(prId)
                .orElseThrow(() -> new EntityNotFoundException("신고 내역을 찾을 수 없습니다."));

        return PostReportDTO.fromEntity(report);
    }

    @Transactional
    @Override
    public void updateReportStatus(Long prId, String statusStr, String memo, String adminUid) {
        PostReport report = postReportRepository.findById(prId)
                .orElseThrow(() -> new EntityNotFoundException("신고 내역이 없습니다."));

        ReportStatus status = ReportStatus.valueOf(statusStr);
        UserBy admin = userByRepository.findById(adminUid)
                .orElseThrow(() -> new EntityNotFoundException("관리자 정보 없음"));

        report.setStatus(status);
        report.setAdminMemo(memo);
        report.setAdmin(admin);
    }

    @Override
    public Page<PostReportDTO> search(int page, int size, String keyword,
                                      ReportStatus status, ReportReason reason,
                                      LocalDate from, LocalDate to, String sort) {

        // 최신/오래된만 SortSpec 사용, 나머지는 쿼리 자체 ORDER BY 사용
        Sort sortSpec = switch (sort) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "regDate");
            default       -> Sort.by(Sort.Direction.DESC, "regDate"); // latest
        };
        Pageable pageable = PageRequest.of(page, size, sortSpec);

        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Page<PostReport> pageData;

        switch (sort) {
            case "count" -> // 누적 신고 많은 순 (작성자 평생 누적)
                    pageData = postReportRepository.searchOrderByWriterTotal(
                            status, reason, kw, fromDt, toPlusOne, pageable);

            case "votes" -> // 신고 ‘동의(삭제됨)’ 많은 순 (작성자 평생 인정)
                    pageData = postReportRepository.searchOrderByWriterApproved(
                            status, reason, kw, fromDt, toPlusOne, pageable);

            case "oldest" -> // 오래된 순
                    pageData = postReportRepository.search(
                            status, reason, kw, fromDt, toPlusOne, pageable);

            default -> // latest
                    pageData = postReportRepository.search(
                            status, reason, kw, fromDt, toPlusOne, pageable);
        }

        // ⚠️ 카드에 찍을 r.count / r.votes는 "작성자 평생 누적/인정" 값이므로,
        // 이전에 적용한 lifetime 집계 붙이는 로직을 그대로 사용해서 DTO에 주입.
        return attachLifetimeCounts(pageData);
    }

    private Page<PostReportDTO> attachLifetimeCounts(Page<PostReport> pageData) {
        Set<String> writerIds = pageData.getContent().stream()
                .map(r -> r.getPost().getWriter().getUId())
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Map<String, long[]> lifetimeByWriter = new HashMap<>();
        if (!writerIds.isEmpty()) {
            var rows = postReportRepository.aggregateCountsByWriter(writerIds);
            for (Object[] row : rows) {
                String wId = (String) row[0];
                long total = ((Number) row[1]).longValue();
                long approved = row[2] == null ? 0L : ((Number) row[2]).longValue();
                lifetimeByWriter.put(wId, new long[]{ total, approved });
            }
        }

        return pageData.map(r -> {
            String wId = r.getPost().getWriter().getUId();
            long[] agg = lifetimeByWriter.getOrDefault(wId, new long[]{0L,0L});
            long totalReportsOfWriter    = agg[0]; // 누적
            long approvedReportsOfWriter = agg[1]; // 동의(삭제됨)
            return PostReportDTO.fromEntityWithCounts(r, totalReportsOfWriter, approvedReportsOfWriter);
        });
    }


//    @Override
//    public Page<PostReportDTO> search(int page, int size, String keyword,
//                                      ReportStatus status, ReportReason reason,
//                                      LocalDate from, LocalDate to, String sort) {
//
//        Sort sortSpec = switch (sort) {
//            case "oldest" -> Sort.by(Sort.Direction.ASC, "regDate");
//            case "votes"  -> Sort.by(Sort.Direction.DESC, "post.viewCount");
//            case "count"  -> Sort.by(Sort.Direction.DESC, "prId");
//            default       -> Sort.by(Sort.Direction.DESC, "regDate");
//        };
//
//        Pageable pageable = PageRequest.of(page, size, sortSpec);
//
//        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
//        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();
//        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
//
//        // 1) 필터/페이지 적용해서 목록 조회 (그대로)
//        Page<PostReport> pageData = postReportRepository.search(
//                status, reason, kw, fromDt, toPlusOne, pageable);
//
//        // 2) 현재 페이지에 등장한 작성자 IDs 추출
//        Set<String> writerIds = pageData.getContent().stream()
//                .map(r -> r.getPost() != null && r.getPost().getWriter() != null ? r.getPost().getWriter().getUId() : null)
//                .filter(Objects::nonNull)
//                .collect(Collectors.toCollection(LinkedHashSet::new));
//
//        Map<String, long[]> lifetimeByWriter = new HashMap<>();
//        if (!writerIds.isEmpty()) {
//            // 3) 작성자별 신고 누적/인정 집계 조회
//            List<Object[]> rows = postReportRepository.aggregateCountsByWriter(writerIds);
//            for (Object[] row : rows) {
//                String wId     = (String) row[0];
//                long total     = row[1] == null ? 0L : ((Number) row[1]).longValue();
//                long approved  = row[2] == null ? 0L : ((Number) row[2]).longValue();
//                lifetimeByWriter.put(wId, new long[]{ total, approved });
//            }
//        }
//
//        // 4) DTO 매핑 시 "전체 누적/인정" 값 주입
//        return pageData.map(r -> {
//            String wId = (r.getPost() != null && r.getPost().getWriter() != null) ? r.getPost().getWriter().getUId() : null;
//            long[] agg = (wId != null) ? lifetimeByWriter.getOrDefault(wId, new long[]{0L, 0L}) : new long[]{0L, 0L};
//            long totalReportsOfWriter    = agg[0]; // 평생 누적 신고 수
//            long approvedReportsOfWriter = agg[1]; // 평생 '신고 인정(삭제됨)' 수
//            return PostReportDTO.fromEntityWithCounts(r, totalReportsOfWriter, approvedReportsOfWriter);
//        });
//    }

    @Override
    @Transactional
    public ReportSummaryDTO summary(String keyword, ReportReason reason, LocalDate from, LocalDate to) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);

        long total = postReportRepository.countAllForSummary(reason, kw, fromDt, toPlusOne);
        long today = postReportRepository.countTodayForSummary(reason, kw, fromDt, toPlusOne, todayStart, todayEnd);

        long pending = 0, hidden = 0, rejected = 0, deleted = 0;
        List<Object[]> rows = postReportRepository.countByStatusForSummary(reason, kw, fromDt, toPlusOne);
        for (Object[] r : rows) {
            ReportStatus st = (ReportStatus) r[0];
            long cnt = ((Number) r[1]).longValue();
            if (st == ReportStatus.PENDING) pending = cnt;
            else if (st == ReportStatus.HIDDEN) hidden = cnt;
            else if (st == ReportStatus.REJECTED) rejected = cnt;
            else if (st == ReportStatus.DELETED) deleted = cnt;
        }

        return new ReportSummaryDTO(total, today, pending, hidden, rejected, deleted);
    }

//    @Override
//    public Map<String, Long> summary(String keyword, ReportReason reason,
//                                     LocalDate from, LocalDate to) {
//
//        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
//        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();
//        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
//
//        LocalDate today = LocalDate.now();
//        LocalDateTime todayStart = today.atStartOfDay();
//        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();
//
//        long todayCount = postReportRepository.countToday(
//                reason, kw, fromDt, toPlusOne, todayStart, todayEnd
//        );
//
//        List<Object[]> rows = postReportRepository.countByStatus(reason, kw, fromDt, toPlusOne);
//        Map<String, Long> byStatus = new HashMap<>();
//        byStatus.put("PENDING", 0L);
//        byStatus.put("HIDDEN", 0L);
//        byStatus.put("REJECTED", 0L);
//        byStatus.put("DELETED", 0L);
//
//        long total = 0L;
//        for (Object[] r : rows) {
//            ReportStatus st = (ReportStatus) r[0];
//            long cnt = (long) r[1];
//            total += cnt;
//            byStatus.put(st.name(), cnt);
//        }
//
//        Map<String, Long> result = new LinkedHashMap<>();
//        result.put("today", todayCount);
//        result.put("total", total);
//        result.putAll(byStatus);
//        return result;
//    }
}
