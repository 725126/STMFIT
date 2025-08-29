package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.security.ManagerLimitExceededException;
import org.zerock.b01.service.CommunityUserService;
import org.zerock.b01.service.CategoryService;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.FavoriteService;

import java.security.Principal;
import java.util.HashMap;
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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> create(@RequestBody CommunityDTO dto, Principal principal) {
        String loginUid = principal.getName();
        try {
            String communityUrl = communityService.createCommunity(dto, loginUid);
            return ResponseEntity.ok(Map.of("url", communityUrl));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> renameCommunity(@PathVariable Long cid,
                                             @RequestBody Map<String, String> body) {
        String newName = body.get("name");
        communityService.renameCommunity(cid, newName);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/category/save/{cid}")
    @PreAuthorize("isAuthenticated()")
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
    @PreAuthorize("isAuthenticated()")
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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<CommunityUserDTO>> getFavoriteUsers(
            @RequestParam Long cid,
            @ModelAttribute PageRequestDTO requestDTO) {

        log.info("Get favorite users: {}", requestDTO);
        log.info("cid: {}", cid);

        return ResponseEntity.ok(favoriteService.getFavoritesPaged(cid, requestDTO));
    }

    // 차단한 유저 목록 페이징 조회
    @GetMapping("/block")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<CommunityUserDTO>> getBlockedUsers(
            @RequestParam Long cid,
            @ModelAttribute PageRequestDTO requestDTO) {

        return ResponseEntity.ok(communityUserService.getBlockedUsersPaged(cid, requestDTO));
    }


    // 즐겨찾기한 유저 > 차단
    @PostMapping("/block/{cid}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> blockUser(@PathVariable Long cid,
                                       @RequestBody Map<String, String> body, Principal principal) {
        String userId = body.get("userId");

        communityUserService.blockUser(cid, userId, principal.getName());
        return ResponseEntity.ok().build();
    }

    // 차단 해제
    @PostMapping("/unblock/{cid}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> unblockUser(@PathVariable Long cid,
                                         @RequestBody Map<String, String> body, Principal principal) {
        String userId = body.get("userId");
        communityUserService.unblockUser(cid, userId, principal.getName());
        return ResponseEntity.ok().build();
    }

    // 1. 부매니저 지정
    @PostMapping("/promote/{communityId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> promoteToSubManager(@PathVariable Long communityId,
                                                                   @RequestParam String email,
                                                                   Principal principal) {
        try {
            communityUserService.promoteToSubManager(communityId, email, principal.getName());
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "부매니저로 지정되었습니다."
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (IllegalStateException e) { // 한도 초과 등
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

//    @PostMapping("/promote/{communityId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> promoteToSubManager(@PathVariable Long communityId,
//                                                                   @RequestParam String email,
//                                                                   Principal principal) {
//        communityUserService.promoteToSubManager(communityId, email, principal.getName());
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("success", true);
//        response.put("message", "부매니저로 지정되었습니다.");
//
//        return ResponseEntity.ok(response);
//    }


    // 2. 부매니저 권한 취소
    @PostMapping("/demote/{communityId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> demoteToMember(@PathVariable Long communityId,
                                                 @RequestParam String email,
                                                 Principal principal) {
        try {
            communityUserService.demoteToMember(communityId, email, principal.getName());
            return ResponseEntity.ok("부매니저 권한이 해제되었습니다.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("요청이 올바르지 않습니다: " + e.getMessage());
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("권한이 없습니다.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("처리 중 오류가 발생했습니다.");
        }
    }


    // 3. 매니저 권한 위임
    @PostMapping("/delegate/{communityId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> delegateManager(@PathVariable Long communityId,
                                                  @RequestParam String email,
                                                  Principal principal) {
        try {
            communityUserService.delegateManager(communityId, email, principal.getName());
            return ResponseEntity.ok("매니저 권한이 위임되었습니다.");
        } catch (ManagerLimitExceededException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage()); // 409
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage()); // 400
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @PutMapping(value = "/categories/{caId}/restore", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> restore(@PathVariable Long caId) {
        try {
            RestoreResult result = categoryService.restoreCategory(caId);

            Map<String, Object> body = new HashMap<>();
            body.put("success", true);
            body.put("caId", result.caId());
            body.put("restoredPostCount", result.restoredPostCount());

            return ResponseEntity.ok(body);

        } catch (IllegalArgumentException e) {
            // 카테고리 없음
            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);

        } catch (IllegalStateException e) {
            // 이미 PUBLIC 등 비즈니스 충돌
            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
    }

    @PutMapping("/categories/{caId}/color")
    public ResponseEntity<Void> updateColor(
            @PathVariable Long caId,
            @RequestBody ColorUpdateRequest req
    ) {
        // req.colorHex 예: "#3498db"
        categoryService.updateColor(caId, req.getColorHex());
        return ResponseEntity.noContent().build();
    }

    @Getter
    @Setter
    public static class ColorUpdateRequest {
        private String colorHex; // "#RRGGBB" 형태
    }

}
