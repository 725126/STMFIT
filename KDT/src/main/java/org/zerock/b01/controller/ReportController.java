package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.ReportService;

import java.security.Principal;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/community/{cid}/reports")
public class ReportController {
    private final ReportService reportService;
    private final CommunityRepository communityRepository;

    // 신고 목록
    @GetMapping
    @PreAuthorize("isAuthenticated() and @authService.isManagerOrSubManager(#cid, principal.name)")
    public String list(@PathVariable Long cid, Principal principal, Model model) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        model.addAttribute("appid", community.getGame().getAppid());

        return "community/menu/report/list";
    }

    // 신고 상세
    @GetMapping("read/{prId}")
    @PreAuthorize("isAuthenticated() and @authService.isManagerOrSubManager(#cid, principal.name)")
    public String reportRead(@PathVariable Long cid,
                             @PathVariable Long prId,
                             Principal principal,
                             Model model) {

        PostReportDTO reportDTO = reportService.getReportDetail(prId);

        // 소속 검증 (권장)
        if (!reportDTO.getCId().equals(cid)) {
            // 또는 AccessDeniedException/404 처리
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "커뮤니티 불일치");
        }

        model.addAttribute("report", reportDTO);
        return "community/menu/report/read";
    }
}
