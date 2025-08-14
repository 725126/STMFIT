package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.service.ReportService;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminAPIController {

    private final ReportService reportService;

    // 신고 목록 페이지 신고 목록 데이터 가져오기
    @GetMapping("/reports")
    public List<PostReportDTO> getReports() {
        return reportService.getAllReports();
    }
}
