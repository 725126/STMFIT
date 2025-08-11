package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.service.CommunityService;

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

    @GetMapping("/findCommunity")
    public ResponseEntity<?> findGames(@RequestParam("query") String query) {
        List<CommunityDTO> communityDTOs = communityService.findSearchCommunity(query);

        return ResponseEntity.ok(communityDTOs);
    }
}

