package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.service.AdminManageService;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.ReportService;

import java.util.List;

@Slf4j
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/manage")
public class AdminManageAPIController {

    private final AdminManageService adminManageService;

    @GetMapping("/findCommunity")
    public Page<CommunityDTO> findCommunity(@RequestParam("query") String query,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "5") int size) {
        return adminManageService.getReportCommunityList(query, page, size);
    }

    @GetMapping("/findUser")
    public Page<UserByDTO> findUser(@RequestParam("query") String query,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "5") int size) {

        Page<UserByDTO> result = adminManageService.getUserList(query, page, size);

        // 결과 목록도 보고 싶다면 (많으면 주의)
        result.getContent().forEach(user ->
                log.info("User: uId={}, uName={}, uEmail={}",
                        user.getUId(), user.getUName(), user.getUEmail())
        );

        return result;
    }

    @GetMapping("/block/{cId}/{blocked}")
    public String block(@PathVariable("cId") Long cId, @PathVariable("blocked") Boolean blocked) {
        log.info("차단 요청 들어옴! Community ID: {}, {}", cId, blocked);
        adminManageService.blockedCommunity(cId, blocked);
        return "차단 완료";
    }

    @GetMapping("/block/user/{uId}/{blocked}/{days}")
    public String blockUser(@PathVariable("uId") String uId,
                            @PathVariable("blocked") Boolean blocked,
                            @PathVariable("days") int days) {
        log.info("차단 요청 들어옴! Community ID: {}, {}, {}", uId, blocked, days);
        adminManageService.blockedUser(uId, blocked, days);
        return "차단 완료";
    }

    @GetMapping("/subManager/{cId}")
    public List<CommunityUserDTO> subManager(@PathVariable("cId") Long cId) {
        return adminManageService.findSubManager(cId);
    }

    @GetMapping("/dismissal/{cId}/{newManagerId}")
    public String dismissal(@PathVariable("cId") Long cId, @PathVariable("newManagerId") String cuId) {
        adminManageService.dismissal(cId, cuId);
        return "부매니저 [" + cuId + "] 가 매니저로 승격하였습니다.";
    }
}

