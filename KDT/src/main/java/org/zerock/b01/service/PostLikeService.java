package org.zerock.b01.service;

public interface PostLikeService {
    boolean toggleLike(Long postId, String userId);
    long countLikes(Long postId);
    boolean isLikedByUser(Long postId, String userId);
}
