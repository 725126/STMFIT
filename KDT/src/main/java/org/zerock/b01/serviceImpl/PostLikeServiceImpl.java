package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostLike;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.repository.CommentRepository;
import org.zerock.b01.repository.PostLikeRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.PostLikeService;
import org.zerock.b01.service.TimeService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostLikeServiceImpl implements PostLikeService {
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;

    @Transactional
    @Override
    public boolean toggleLike(Long postId, String userId) {
        Post post = postRepository.findById(postId).orElseThrow();
        UserBy user = userByRepository.findById(userId).orElseThrow();

        Optional<PostLike> existing = postLikeRepository.findByUserAndPost(user, post);

        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
            post.setLikesCount(post.getLikesCount() - 1);
            return false; // 좋아요 취소됨
        } else {
            postLikeRepository.save(PostLike.builder().user(user).post(post).build());
            post.setLikesCount(post.getLikesCount() + 1);
            return true; // 좋아요 추가됨
        }
    }

    @Override
    public long countLikes(Long postId) { // 삭제 예정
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

    @Override
    public List<PostDTO> findLikePostsByUserId(String userId){
        return postLikeRepository.findLikePosts(userId).stream()
                .map(post -> PostDTO.builder()
                        .pId(post.getPid())
                        .writer(post.getWriter())
                        .category(post.getCategory())
                        .title(Jsoup.parse(post.getTitle()).text())
                        .content(Jsoup.parse(post.getContent()).text())
                        .thumbnailUrl(post.getCategory().getCommunity().getGame().getThumbnailUrl())
                        .commentCount(commentRepository.findCommentCountByPostId(post.getPid()))
                        .timeAgo(TimeService.calculateTimeAgo(post.getRegDate()))
                        .build()).toList();
    }
}
