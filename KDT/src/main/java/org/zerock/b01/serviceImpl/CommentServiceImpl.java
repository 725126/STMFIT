package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Comment;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.CommentDTO;
import org.zerock.b01.repository.CommentRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.CommentService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final CommentRepository commentRepository;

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

        Comment saved = commentRepository.save(comment);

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
                        .date(comment.getRegDate().format(DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm")))
                        .build())
                .toList();
    }

    @Transactional
    public void updateComment(Long commentId, String content, String userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글이 존재하지 않습니다."));

        // 작성자 확인
        if (!comment.getUser().getUId().equals(userId)) {
            throw new AccessDeniedException("수정 권한이 없습니다.");
        }

        comment.edit(content); // 수정
    }

}
