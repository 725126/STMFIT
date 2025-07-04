package org.zerock.b01.controller;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.CommentDTO;
import org.zerock.b01.service.CommentService;

import java.security.Principal;
import java.util.List;

@Slf4j
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comment")
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> create(@RequestBody CommentDTO commentDTO, Principal principal) {
        try {
            log.info("Create comment: {}", commentDTO);
            CommentDTO result = commentService.createComment(commentDTO, principal.getName());
            return ResponseEntity.ok(result); // 댓글 내용과 날짜, 작성자 닉네임 등 반환
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("댓글 등록 실패");
        }
    }

    // 무한 스크롤용 뷰 렌더링
    @GetMapping("/list/{pid}")
    @ResponseBody
    public List<CommentDTO> getCommentsPaged(@PathVariable("pid") Long postId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        List<CommentDTO> comments = commentService.getCommentsForPost(postId, page, size);
        log.info("getCommentsPaged: {}", comments);

        return comments;
    }
}
