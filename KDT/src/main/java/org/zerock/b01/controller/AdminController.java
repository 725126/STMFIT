package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.b01.dto.CommunityBlockDTO;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.domain.ReportReason;
import org.zerock.b01.domain.ReportStatus;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.service.PageService;
import org.zerock.b01.service.ReportService;

import java.security.Principal;
import java.util.Objects;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final ReportService reportService;
    private final PageService pageService;


    // 신고 목록
    @GetMapping("/communityManage")
    public String communityManage(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "5") int size,
                             Model model) {

        Page<CommunityDTO> communityPage = pageService.getCommunityList(page, size);

        log.info("communityPage: totalElements={}, totalPages={}, contentSize={}",
                communityPage == null ? -1 : communityPage.getTotalElements(),
                communityPage == null ? -1 : communityPage.getTotalPages(),
                communityPage == null ? -1 : communityPage.getContent().size());

        if (communityPage != null && !communityPage.getContent().isEmpty()) {
            CommunityDTO first = communityPage.getContent().get(0);
            log.info("첫 번째 content 객체: {}", first);
        } else {
            log.info("content가 비어있거나 null입니다.");
        }

        model.addAttribute("community", communityPage); // 리스트만 전달
        model.addAttribute("currentPage", page + 1);
        model.addAttribute("totalPages", communityPage.getTotalPages());

        return "admin/communityManage";
    }

    // 신고 목록
//    @PreAuthorize("isAuthenticated()")
//    @GetMapping("/report/list")
//    public String reportList(@RequestParam(defaultValue = "0") int page,
//                             @RequestParam(defaultValue = "10") int size,
//                             Model model) {
//
//        Page<PostReportDTO> reportPage = reportService.getReportList(page, size);
//
//        model.addAttribute("reportPage", reportPage);
//        model.addAttribute("currentPage", page + 1);
//        model.addAttribute("totalPages", reportPage.getTotalPages());
//
//        return "admin/report/list";
//    }
//
//    @PreAuthorize("isAuthenticated()")
//    @GetMapping("/list")
//    public String list(@RequestParam(defaultValue = "0") int page,
//                       @RequestParam(defaultValue = "10") int size,
//                       Model model) {
//
//        Page<PostReportDTO> reportPage = reportService.getReportList(page, size);
//
//        model.addAttribute("reportPage", reportPage);
//        model.addAttribute("currentPage", page + 1);
//        model.addAttribute("totalPages", reportPage.getTotalPages());
//
//        return "admin/list";
//    }


    // 처리 중
    // 신고 내용 상세 페이지
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/report/read/{prId}")
    public String reportRead(@PathVariable("prId") Long prId, Principal principal, Model model) {
        PostReportDTO reportDTO = reportService.getReportDetail(prId);

        model.addAttribute("report", reportDTO);

        return "admin/report/read";
    }
}