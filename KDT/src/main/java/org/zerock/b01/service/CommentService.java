package org.zerock.b01.service;

import org.zerock.b01.dto.CommentDTO;

import java.util.List;

public interface CommentService {
    CommentDTO createComment(CommentDTO commentDTO, String userId);
    List<CommentDTO> getCommentsForPost(Long postId, int page, int size);
    List<CommentDTO> getCommentsForUser(String uId);
    void updateComment(Long commentId, String content, String userId);
    void deleteComment(Long commentId, String username) throws IllegalAccessException;
    RecommendResult recommendComment(Long commentId, String userId);
    record RecommendResult(int count, boolean recommended) {}
}
