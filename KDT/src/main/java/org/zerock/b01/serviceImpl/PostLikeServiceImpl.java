package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostLike;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.PostLikeRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.PostLikeService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostLikeServiceImpl implements PostLikeService {
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final PostLikeRepository postLikeRepository;

    @Transactional
    @Override
    public boolean toggleLike(Long postId, String userId) {
        Post post = postRepository.findById(postId).orElseThrow();
        UserBy user = userByRepository.findById(userId).orElseThrow();

        Optional<PostLike> existing = postLikeRepository.findByUserAndPost(user, post);

        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
            return false; // 좋아요 취소됨
        } else {
            postLikeRepository.save(PostLike.builder().user(user).post(post).build());
            return true; // 좋아요 추가됨
        }
    }

    @Override
    public long countLikes(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow();
        return postLikeRepository.countByPost(post);
    }

    @Override
    public boolean isLikedByUser(Long postId, String userId) {
        if (userId == null) return false;
        Post post = postRepository.findById(postId).orElseThrow();
        UserBy user = userByRepository.findById(userId).orElseThrow();
        return postLikeRepository.existsByUserAndPost(user, post);
    }
}
