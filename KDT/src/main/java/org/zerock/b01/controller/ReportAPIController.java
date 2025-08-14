package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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

    // 3. 신고 로직 구현

    @PreAuthorize("isAuthenticated()")
    @PostMapping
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

    // 신고 상세 페이지 > 신고 처리
    @PreAuthorize("isAuthenticated()") // 필요하면 hasRole('ADMIN')로 강화
    @PutMapping(
            value = "/{prId}/status",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>> updateReport(
            @PathVariable Long prId,
            @Valid @RequestBody UpdateReportRequest req,
            Principal principal) {

        // ENUM 안정 파싱
        final ReportStatus status;
        try {
            status = ReportStatus.valueOf(req.status().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("result","fail","message","status 값이 유효하지 않습니다."));
        }

        // 메모 길이(선택 사항) 방어
        final String memo = req.memo() == null ? "" : req.memo().trim();
        if (memo.length() > 100) {
            return ResponseEntity.badRequest()
                    .body(Map.of("result","fail","message","메모는 100자 이하여야 합니다."));
        }

        try {
            boolean hasBlockingReports = reportService.updateReportStatus(prId, status.name(), memo, principal.getName());
            return ResponseEntity.ok(Map.of(
                    "result","success",
                    "message","처리 완료",
                    "prId", prId,
                    "status", status.name(),
                    "hasReports", hasBlockingReports
            ));
        } catch (EntityNotFoundException e) { // 서비스에서 던지는 예외 매핑
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("result","fail","message", e.getMessage()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("result","fail","message","권한이 없습니다."));
        } catch (Exception e) {
            // 로그는 AOP/ControllerAdvice에서 처리해도 좋음
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("result","error","message","처리 실패"));
        }
    }

    // 요청 DTO (검증 포함)
    public record UpdateReportRequest(
            @NotBlank(message = "status는 필수입니다.") String status,
            @Size(max = 1000, message = "메모는 1000자 이하여야 합니다.") String memo
    ) {}
//    @PreAuthorize("isAuthenticated()")
//    @PutMapping("/{prId}/status")
//    public ResponseEntity<?> updateReport(@PathVariable Long prId,
//                                          @RequestBody Map<String, String> body,
//                                          Principal principal) {
//        try {
//            String statusStr = body.get("status");
//            String memo = body.get("memo");
//            String adminUid = principal.getName();
//
//            reportService.updateReportStatus(prId, statusStr, memo, adminUid);
//            return ResponseEntity.ok("처리 완료");
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("처리 실패");
//        }
//    }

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
