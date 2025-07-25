package org.zerock.b01.service;

import org.zerock.b01.dto.PostDTO;

import java.util.List;

public interface PostLikeService {
    boolean toggleLike(Long postId, String userId);
    long countLikes(Long postId);
    boolean isLikedByUser(Long postId, String userId);
    List<PostDTO> findLikePostsByUserId(String userId);
}
