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

    // 게시글 신고
    @Transactional
    @Override
    public void reportPost(PostReportDTO dto, String userId) {
        Post post = postRepository.findById(dto.getPid())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));

        UserBy reporter = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저 정보 없음"));

        UserBy writer = post.getWriter();
        writer.incrementTotalReports();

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

        PostReportDTO dto = PostReportDTO.fromEntity(report);
        Post post = report.getPost();
        dto.setPostTotalReports(postReportRepository.countByPost(post));

        boolean hasBlocking = postReportRepository.existsByPostAndStatusIn(
                post, List.of(ReportStatus.PENDING, ReportStatus.HIDDEN, ReportStatus.DELETED)
        );

        dto.setHasBlockingReports(hasBlocking);

        return dto;
    }

    @Transactional
    @Override
    public boolean updateReportStatus(Long prId, String statusStr, String memo, String adminUid, Boolean forceReject) {
        // void로 바꾸기
        PostReport report = postReportRepository.findById(prId)
                .orElseThrow(() -> new EntityNotFoundException("신고 내역이 없습니다."));

        // 1) 입력값 검증 (레거시 값 호환 포함)
        ReportStatus newStatus;
        try {
            // 혹시 "DELETE"로 오는 구버전 대응
            String normalized = "DELETE".equalsIgnoreCase(statusStr) ? "DELETED" : statusStr;
            newStatus = ReportStatus.valueOf(normalized.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("잘못된 상태 값입니다: " + statusStr);
        }

        UserBy admin = userByRepository.findById(adminUid)
                .orElseThrow(() -> new EntityNotFoundException("관리자 정보 없음"));
        // 필요 시 관리자 권한 체크 (예: hasRole)
        // if (!isAdmin(admin)) throw new AccessDeniedException("관리자 권한 없음");

        Post post = report.getPost();
        UserBy writer = post.getWriter();

        ReportStatus oldStatus = report.getStatus(); // null 가능 (초기 미처리)

        // 다른 신고 건에 'HIDDEN/DELETED/PENDING' 이 있는 지 여부
        boolean hasBlockingReports = false;

        // 2) 상태 전이별 사이드 이펙트는 "변경될 때만" 적용
        if (oldStatus != newStatus || Boolean.TRUE.equals(forceReject)) {
            switch (newStatus) {
                case DELETED -> {
                    // 승인 카운트 ++ (중복 방지)
                    writer.incrementApprovedReports(); // 내부에서 null/초깃값 처리 & not overflow
                    // 게시글 숨김/삭제 예정 마킹
                    post.setVisibility(Visibility.DELETED);
                    // 30일 후 삭제 예정 시각 기록 (배치용)
                    post.setDeleteDueAtPlus30Days();
                }
                case HIDDEN -> {
                    // 보류 시 게시글 숨김
                    post.setVisibility(Visibility.HIDDEN);
                    // 삭제 예정값이 있었다면 해제
                    post.clearDeleteDueAtIfAny();
                    // 이전 상태가 삭제일 때만 --
                    if (oldStatus == ReportStatus.DELETED) {
                        writer.decrementApprovedReports(); // 내부에서 0 미만 방지
                    }
                }
                case REJECTED -> { // 총 신고 수 조정은 물리 삭제 시 진행
                    // 반려 시 승인카운트 조정
                    // 이전 상태가 삭제일 때만 --
                    if (oldStatus == ReportStatus.DELETED) {
                        writer.decrementApprovedReports(); // 내부에서 0 미만 방지
                    }
                    // 다른 신고 건이 더 이상 'HIDDEN/DELETED/PENDING'이 없으면 복원
                    hasBlockingReports = postReportRepository.existsByPostAndStatusIn(
                            post, List.of(ReportStatus.PENDING, ReportStatus.HIDDEN, ReportStatus.DELETED)
                    );
                    if (!hasBlockingReports || Boolean.TRUE.equals(forceReject)) {
                        post.setVisibility(Visibility.PUBLIC);
                        // 삭제 예정값이 있었다면 해제
                        post.clearDeleteDueAtIfAny();
                        hasBlockingReports = false;
                    }
                }
                case PENDING -> {
                    // 되돌리기 케이스가 필요하면 정의: 예) 관리자 오조작 롤백
                    // 필요 시 가시성/카운트 재조정
                }
            }
        }

        // 3) 공통 업데이트
        if (Boolean.TRUE.equals(forceReject)) { // 3.A) 일괄 업데이트
            // 3.A.1) 대상 글의 모든 신고 로드
            List<PostReport> all = postReportRepository.findByPost(post);

            // 3.A.2) 통일 전/후 DELETED 개수 비교 → approvedReports 보정에 사용
            long beforeDeleted = all.stream().filter(r -> r.getStatus() == ReportStatus.DELETED).count();
            long afterDeleted  = (newStatus == ReportStatus.DELETED) ? all.size() : 0L;
            long delta = afterDeleted - beforeDeleted; // +면 증가, -면 감소

            // 3.A.3) 모든 신고 상태/메모/관리자 통일
            for (PostReport r : all) {
                // 동일 상태로 이미 세팅된 건도 메모/관리자는 최신화
                r.setStatus(newStatus);
                r.setAdminMemo(memo);
                r.setAdmin(admin);
            }
            // 3.A.4) 승인 카운트 보정 (신고건 수 기준)
            if (delta > 0) {
                for (int i = 0; i < delta; i++) writer.incrementApprovedReports();
            } else if (delta < 0) {
                for (int i = 0; i < Math.abs(delta); i++) writer.decrementApprovedReports();
            }

            hasBlockingReports = false;

        } else { // 3.B) 단일 업데이트
            report.setStatus(newStatus);
            report.setAdminMemo(memo);
            report.setAdmin(admin);
        }

        return hasBlockingReports;

        // 영속성 컨텍스트에 붙어 있으니 @Transactional이면 flush 자동
        // 필요 시 명시적 save 호출 가능:
        // postReportRepository.save(report);
    }


//    @Transactional
//    @Override
//    public void updateReportStatus(Long prId, String statusStr, String memo, String adminUid) {
//        PostReport report = postReportRepository.findById(prId)
//                .orElseThrow(() -> new EntityNotFoundException("신고 내역이 없습니다."));
//
//        ReportStatus status = ReportStatus.valueOf(statusStr);
//        UserBy admin = userByRepository.findById(adminUid)
//                .orElseThrow(() -> new EntityNotFoundException("관리자 정보 없음"));
//
//        UserBy writer = report.getPost().getWriter();
//        Post reportPost = report.getPost();
//
//        if (status == ReportStatus.DELETED) { // 신고 승인 > 30일 뒤 게시글 물리 삭제
//            writer.incrementApprovedReports(); // 승인된 신고 수 ++
//            reportPost.setVisibility(PostVisibility.DELETED);
//        } else if (status == ReportStatus.REJECTED) { // 신고 반려 > 30일 뒤 해당 신고글 물리 삭제
//            writer.decrementTotalReports(); // 신고 누적 --
//        } else if (status == ReportStatus.HIDDEN) { // 신고 보류 > 게시글 숨김처리만
//            reportPost.setVisibility(PostVisibility.HIDDEN);
//        }
//
//        report.setStatus(status);
//        report.setAdminMemo(memo);
//        report.setAdmin(admin);
//    }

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
}
