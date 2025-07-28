package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.service.CommunityUserService;
import org.zerock.b01.service.CategoryService;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.FavoriteService;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/community")
public class CommunityAPIController {
    private final CommunityService communityService;
    private final CommunityUserService communityUserService;
    private final CategoryService categoryService;
    private final FavoriteService favoriteService;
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

    @PostMapping("/category/save/{cid}")
    public ResponseEntity<?> saveCategories(
            @PathVariable Long cid,
            @RequestBody List<CategoryDTO> categories) {
        log.info("Save categories: {}", categories);

        if (cid != null) {
            categoryService.saveCategoryList(categories, cid);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/invite-url/save/{cid}")
    public ResponseEntity<?> updateInviteUrl(@PathVariable Long cid, @RequestBody Map<String, String> body) {
        String inviteUrl = body.get("inviteUrl");

        if (cid != null) {
            communityService.updateInviteUrl(inviteUrl, cid);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    // 즐겨찾기 유저 목록 페이징 조회
    @GetMapping("/favorite")
    public ResponseEntity<PageResponseDTO<CommunityUserDTO>> getFavoriteUsers(
            @RequestParam Long cid,
            @ModelAttribute PageRequestDTO requestDTO) {

        log.info("Get favorite users: {}", requestDTO);
        log.info("cid: {}", cid);

        return ResponseEntity.ok(favoriteService.getFavoritesPaged(cid, requestDTO));
    }

    // 차단한 유저 목록 페이징 조회
    @GetMapping("/block")
    public ResponseEntity<PageResponseDTO<CommunityUserDTO>> getBlockedUsers(
            @RequestParam Long cid,
            @ModelAttribute PageRequestDTO requestDTO) {

        return ResponseEntity.ok(communityUserService.getBlockedUsersPaged(cid, requestDTO));
    }


    // 즐겨찾기한 유저 > 차단
    @PostMapping("/block/{cid}")
    public ResponseEntity<?> blockUser(@PathVariable Long cid,
                                       @RequestBody Map<String, String> body, Principal principal) {
        String userId = body.get("userId");

        communityUserService.blockUser(cid, userId, principal.getName());
        return ResponseEntity.ok().build();
    }

    // 즐겨찾기한 유저 > 차단 해제
    @PostMapping("/unblock/{cid}")
    public ResponseEntity<?> unblockUser(@PathVariable Long cid,
                                         @RequestBody Map<String, String> body, Principal principal) {
        String userId = body.get("userId");
        communityUserService.unblockUser(cid, userId, principal.getName());
        return ResponseEntity.ok().build();
    }

    // 1. 부매니저 지정
    @PostMapping("/promote/{communityId}")
    public ResponseEntity<String> promoteToSubManager(@PathVariable Long communityId,
                                                      @RequestParam String email,
                                                      Principal principal) {
        communityUserService.promoteToSubManager(communityId, email, principal.getName());
        return ResponseEntity.ok("지정 완료");
    }

    // 2. 부매니저 권한 취소
    @PostMapping("/demote/{communityId}")
    public ResponseEntity<String> demoteToMember(@PathVariable Long communityId,
                                                 @RequestParam String email,
                                                 Principal principal) {
        communityUserService.demoteToMember(communityId, email, principal.getName());
        return ResponseEntity.ok("해제 완료");
    }

    // 3. 매니저 권한 위임
    @PostMapping("/delegate/{communityId}")
    public ResponseEntity<String> delegateManager(@PathVariable Long communityId,
                                                  @RequestParam String email,
                                                  Principal principal) {
        communityUserService.delegateManager(communityId, email, principal.getName());
        return ResponseEntity.ok("위임 완료");
    }

}
