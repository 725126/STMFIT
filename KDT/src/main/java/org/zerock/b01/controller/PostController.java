package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.service.PostService;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/post")
public class PostController {
    private final PostService postService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody PostDTO postDTO, Principal principal) {
        try {
            log.info("Creating post: {}", postDTO);
            Long pid = postService.create(postDTO, principal.getName());
            return ResponseEntity.ok(pid); // ← pid를 응답, 본문으로 전달
        } catch (Exception e) {
            log.error("게시글 등록 실패", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("등록 실패");
        }
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/delete/{pid}")
    public ResponseEntity<Map<String, String>> deletePost(@PathVariable("pid") Long pid, Principal principal) {
        log.info("Deleting post: {}", pid);
        String appid = postService.deletePost(pid, principal.getName());

        Map<String, String> response = new HashMap<>();
        response.put("appid", appid);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @PutMapping("/update/{pid}")
    public ResponseEntity<?> update(@PathVariable("pid") Long pid,
                                    @RequestBody PostDTO postDTO,
                                    Principal principal) {
        try {
            log.info("Updating post pid: {}", pid);
            log.info("Updating post: {}", postDTO);
            postService.update(pid, postDTO, principal.getName());
            return ResponseEntity.ok("수정 완료");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("수정 실패");
        }
    }


}
