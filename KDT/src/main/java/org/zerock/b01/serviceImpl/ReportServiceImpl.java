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
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.PostReportRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.ReportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
//    @Override
//    public Page<PostReportDTO> getFilterPagedReportList(ReportStatus status, String keyword, Pageable pageable) {
//
//        return postReportRepository.findByFilterPaged(status, keyword, pageable)
//                .map(PostReportDTO::fromEntity);
//    }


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

        // 정렬 분기
        Sort sortSpec = switch (sort) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "regDate");
            case "votes"  -> Sort.by(Sort.Direction.DESC, "post.viewCount"); // 필요 시 votes 컬럼으로 교체
            case "count"  -> Sort.by(Sort.Direction.DESC, "prId"); // 별도 지표가 있으면 교체
            default       -> Sort.by(Sort.Direction.DESC, "regDate"); // latest
        };

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        log.info("keyword {}", keyword);
        log.info("status: {}", status);
        log.info("reason: {}", reason);
        log.info("from: {}", from);
        log.info("to: {}", to);
        log.info("sort: {}", sort);

        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Page<PostReport> pageData = postReportRepository.search(
                status, reason, kw, fromDt, toPlusOne, pageable);

        return pageData.map(PostReportDTO::fromEntity);
    }

    @Override
    public Map<String, Long> summary(String keyword, ReportReason reason,
                                     LocalDate from, LocalDate to) {

        LocalDateTime fromDt = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toPlusOne = (to == null) ? null : to.plusDays(1).atStartOfDay();
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();

        long todayCount = postReportRepository.countToday(
                reason, kw, fromDt, toPlusOne, todayStart, todayEnd
        );

        List<Object[]> rows = postReportRepository.countByStatus(reason, kw, fromDt, toPlusOne);
        Map<String, Long> byStatus = new HashMap<>();
        byStatus.put("PENDING", 0L);
        byStatus.put("HIDDEN", 0L);
        byStatus.put("REJECTED", 0L);
        byStatus.put("DELETED", 0L);

        long total = 0L;
        for (Object[] r : rows) {
            ReportStatus st = (ReportStatus) r[0];
            long cnt = (long) r[1];
            total += cnt;
            byStatus.put(st.name(), cnt);
        }

        Map<String, Long> result = new LinkedHashMap<>();
        result.put("today", todayCount);
        result.put("total", total);
        result.putAll(byStatus);
        return result;
    }
}
