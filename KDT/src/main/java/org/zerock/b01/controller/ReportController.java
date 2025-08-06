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

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/report")
public class ReportController {
    private final ReportService reportService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/post")
    public ResponseEntity<?> reportPost(@RequestBody PostReportDTO dto, Principal principal) {
        try {
            reportService.reportPost(dto, principal.getName());
            return ResponseEntity.ok("신고 완료");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("신고 처리 중 오류 발생");
        }
    }
}
