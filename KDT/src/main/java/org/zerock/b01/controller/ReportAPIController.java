package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.ReportReason;
import org.zerock.b01.domain.ReportStatus;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.dto.ReportSummaryDTO;
import org.zerock.b01.service.ReportService;

import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class ReportAPIController {
    private static final Logger log = LogManager.getLogger(ReportAPIController.class);
    private final ReportService reportService;

    // 1. 정럴 구현
    // >> 신고 누적 많은 순
    // >> 신고 인정 많은 순
    // 2. 숫자들 렌더
    // 3. 신고 로직 구현

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/post")
    public ResponseEntity<Map<String, Object>> reportPost(@RequestBody PostReportDTO dto, Principal principal) {
        Map<String, Object> body = new HashMap<>();
        try {
            reportService.reportPost(dto, principal.getName());
            body.put("success", true);
            body.put("message", "신고가 접수되었습니다.");
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            body.put("success", false);
            body.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(body);
        } catch (IllegalStateException e) { // 중복 신고
            body.put("success", false);
            body.put("message", e.getMessage());
            return ResponseEntity.ok(body); // 200으로 내려도 됨 (409 대신)
        } catch (Exception e) {
            body.put("success", false);
            body.put("message", "신고 처리 중 오류 발생");
            return ResponseEntity.internalServerError().body(body);
        }
    }

    @PreAuthorize("isAuthenticated()") // 필요 시 hasRole('ADMIN')로 변경
    @GetMapping
    public Page<PostReportDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) ReportReason reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "latest") String sort
    ) {
        Page<PostReportDTO> postReportDTOPage = reportService.search(page, size, keyword, status, reason, from, to, sort);
        log.info(postReportDTOPage.get());

        return postReportDTOPage;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/summary")
    public ReportSummaryDTO summary(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ReportReason reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return reportService.summary(keyword, reason, from, to);
    }

}
