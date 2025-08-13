package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.ReportService;

import java.io.Serializable;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@Slf4j
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/communityManage")
public class CommunityManageAPIController {

    private final CommunityService communityService;
    private final ReportService reportService;

    @GetMapping("/findCommunity")
    public Page<CommunityDTO> findGames(@RequestParam("query") String query,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "5") int size) {
        return reportService.getReportCommunityList(query, page, size);
    }
}

