package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.service.ReportService;

import java.security.Principal;
import java.time.LocalDate;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/reports")
public class ReportController {
    private final ReportService reportService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public String list(Model model) {
        return "admin/list";
    }

    // 처리 중
    // 신고 내용 상세 페이지
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/read/{prId}")
    public String reportRead(@PathVariable("prId") Long prId, Principal principal, Model model) {
        PostReportDTO reportDTO = reportService.getReportDetail(prId);

        model.addAttribute("report", reportDTO);

        return "admin/report/read";
    }

}
