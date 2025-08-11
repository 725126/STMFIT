package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.service.ReportService;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/report")
public class ReportController {
    private final ReportService reportService;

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

}
