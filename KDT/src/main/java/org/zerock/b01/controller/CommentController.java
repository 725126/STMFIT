package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.CommentDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.repository.CommentRepository;
import org.zerock.b01.service.CommentService;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comment")
public class CommentController {
    private static final Logger log = LogManager.getLogger(CommentController.class);
    private final CommentService commentService;
    private final CommentRepository commentRepository;

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> create(@RequestBody CommentDTO commentDTO, Principal principal) {
        try {
            log.info("Create comment: {}", commentDTO);
            CommentDTO result = commentService.createComment(commentDTO, principal.getName());
            int totalComments = commentRepository.countVisibleByPostId(commentDTO.getPostId());
            int totalPages = totalComments / 12;
            if (totalComments % 12 > 0) {
                totalPages++;
            }
            return ResponseEntity.ok(Map.of("totalPages", totalPages));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("댓글 등록 실패");
        }
    }

    @PutMapping("/update/{commentId}")
    public ResponseEntity<Map<String, Object>> updateComment(@PathVariable Long commentId,
                                                             @RequestBody Map<String, String> body,
                                                             Principal principal) {
        Map<String, Object> response = new HashMap<>();

        try {
            log.info("Update comment: {}", commentId);
            String content = body.get("content");
            commentService.updateComment(commentId, content, principal.getName());

            response.put("result", "success");
            response.put("updatedContent", content);
            return ResponseEntity.ok(response);

        } catch (AccessDeniedException e) {
            response.put("result", "fail");
            response.put("message", "수정 권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

        } catch (IllegalArgumentException e) {
            response.put("result", "fail");
            response.put("message", "해당 댓글이 존재하지 않습니다.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

        } catch (Exception e) {
            log.error("댓글 수정 중 예외 발생", e);
            response.put("result", "error");
            response.put("message", "댓글 수정 중 오류가 발생했습니다.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
