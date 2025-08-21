package org.zerock.b01.serviceImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CommentDTO;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommentService;
import org.zerock.b01.service.TimeService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final CommentRepository commentRepository;
    private final CommentRecommendRepository commentRecommendRepository;
    private final CommunityUserRepository communityUserRepository;
    private final ModelMapper modelMapper;

    @Transactional
    @Override
    public CommentDTO createComment(CommentDTO commentDTO, String userId) {
        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new IllegalArgumentException("게시글 없음"));

        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(commentDTO.getContent())
                .hidden(false)
                .recommendCount(0)
                .build();

        user.calculate("comment", 0, "add");

        Comment saved = commentRepository.save(comment);

        // 댓글 수++
        post.incrementCommentCount();

        return CommentDTO.builder()
                .userId(userId)
                .commentId(saved.getCoId())
                .nickname(user.getUName())
                .profileUrl(user.getUrl() == null || user.getUrl().isEmpty()
                        ? "https://cdn-icons-png.flaticon.com/512/149/149071.png"
                        : user.getUrl())
                .content(saved.getContent())
                .date(saved.getRegDate().format(DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm")))
                .build();
    }

    @Override
    public List<CommentDTO> getCommentsForPost(Long postId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> result = commentRepository.findPagedByPostId(postId, pageable);

        return result.getContent().stream().map(comment -> CommentDTO.builder()
                        .userId(comment.getUser().getUId())
                        .commentId(comment.getCoId())
                        .nickname(comment.getUser().getUName())
                        .profileUrl(comment.getUser().getUrl() == null || comment.getUser().getUrl().isEmpty()
                                ? "https://cdn-icons-png.flaticon.com/512/149/149071.png"
                                : comment.getUser().getUrl())
                        .content(comment.getContent())
                        .recommendCount(comment.getRecommendCount())
                        .date(comment.getRegDate().format(DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm")))
                        .build())
                .toList();
    }

    @Override
    public List<CommentDTO> getCommentsForUser(String uId) {
        return commentRepository.findCommentByUId(uId).stream().map(comment -> {
            CommentDTO dto = modelMapper.map(comment, CommentDTO.class);
            dto.setCommentId(comment.getCoId());
            dto.setPostId(comment.getPost().getPid());
            dto.setUserId(comment.getUser().getUId());
            dto.setContent(comment.getContent());
            dto.setNickname(comment.getUser().getUName());
            dto.setProfileUrl(comment.getUser().getUrl());
            dto.setRecommendCount(comment.getRecommendCount());
            dto.setPost(comment.getPost());
            dto.setDate(comment.getRegDate().format(DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm")));
            dto.setTimeAgo(TimeService.calculateTimeAgo(comment.getRegDate()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void updateComment(Long commentId, String content, String userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글이 존재하지 않습니다."));

        // 작성자 확인
        if (!comment.getUser().getUId().equals(userId)) {
            throw new AccessDeniedException("수정 권한이 없습니다.");
        }

        comment.edit(content); // 수정
    }

    @Transactional
    @Override
    public void deleteComment(Long commentId, String username) throws IllegalAccessException {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글이 존재하지 않습니다."));

        boolean isWriter = comment.getUser().getUId().equals(username);

        // 댓글이 속한 커뮤니티 가져오기
        Community community = comment.getPost().getCategory().getCommunity();

        // 커뮤니티 매니저 또는 부매니저 여부 확인
        UserBy user = userByRepository.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        boolean isManagerOrSub = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                .orElse(false);

        if (!isWriter && !isManagerOrSub) {
            throw new IllegalAccessException("삭제 권한이 없습니다.");
        }

        Post post = comment.getPost();
        // 1) 댓글 추천 먼저 정리
        commentRecommendRepository.deleteByComment(comment);

        // 2) 댓글 수 --
        post.decrementCommentCount();

        // 3) 활동점수 등 로직 유지
        user.calculate("comment", 0, "sub");

        // 4) 댓글 삭제
        commentRepository.delete(comment);
    }


    @Transactional
    @Override
    public RecommendResult recommendComment(Long commentId, String userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("댓글이 존재하지 않습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 사용자입니다."));

        Optional<CommentRecommend> existing = commentRecommendRepository.findByCommentAndUser(comment, user);

        boolean isRecommended;
        if (existing.isPresent()) {
            commentRecommendRepository.delete(existing.get());
            comment.decreaseRecommend();
            isRecommended = false;
        } else {
            CommentRecommend recommend = CommentRecommend.builder()
                    .comment(comment)
                    .user(user)
                    .build();
            commentRecommendRepository.save(recommend);
            comment.increaseRecommend();
            isRecommended = true;
        }

        return new RecommendResult(comment.getRecommendCount(), isRecommended);
    }

}
