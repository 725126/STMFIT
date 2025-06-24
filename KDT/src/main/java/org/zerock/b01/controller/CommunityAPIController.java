package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.service.CommunityService;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/community")
public class CommunityAPIController {
    private final CommunityService communityService;
    private final CommunityRepository communityRepository;

    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> create(@RequestBody CommunityDTO dto, Principal principal) {
        String loginUid = principal.getName();
        String communityUrl = communityService.createCommunity(dto, loginUid);
        return ResponseEntity.ok(Map.of("url", communityUrl));
    }

    @GetMapping("/check")
    public ResponseEntity<?> checkCommunity(@RequestParam String appid) {
        Optional<Community> result = communityRepository.findByGame_Appid(appid);
        if (result.isPresent()) {
            return ResponseEntity.ok(Map.of("exists", true, "url", result.get().getUrl()));
        } else {
            return ResponseEntity.ok(Map.of("exists", false));
        }
    }

    @PutMapping("/{cid}/rename")
    public ResponseEntity<?> renameCommunity(@PathVariable Long cid,
                                             @RequestBody Map<String, String> body) {
        String newName = body.get("name");
        communityService.renameCommunity(cid, newName);
        return ResponseEntity.ok().build();
    }
}
