package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.service.CommunityService;

import java.security.Principal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/community")
public class CommunityAPIController {
    private final CommunityService communityService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> create(@RequestBody CommunityDTO dto, Principal principal) {
        String loginUid = principal.getName();
        String communityUrl = communityService.createCommunity(dto, loginUid);
        return ResponseEntity.ok(Map.of("url", communityUrl));
    }
}
