package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostImage;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.PostImageRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.PostService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@Log4j2
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final UserByRepository userByRepository;
    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;
    private final PostImageRepository postImageRepository;

    @Override
    @Transactional
    public Long create(PostDTO postDTO, String writerId) {
        UserBy writer = userByRepository.findById(writerId)
                .orElseThrow(() -> new IllegalArgumentException("[write] 존재하지 않는 사용자입니다."));
        Category category = categoryRepository.findById(postDTO.getCaId())
                .orElseThrow(() -> new IllegalArgumentException("[write] 존재하지 않는 카테고리입니다."));

        String thumbnailUrl = extractThumbnailUrl(postDTO.getContent());

        Long pid = null;

        log.info("thumbnailUrl: {}", thumbnailUrl);

        Post post = Post.builder()
                .writer(writer)
                .category(category)
                .title(postDTO.getTitle())
                .content(postDTO.getContent())
                .thumbnailUrl(thumbnailUrl)
                .viewCount(0)
                .build();

        pid = postRepository.save(post).getPid();

        // 1. 에디터에서 사용한 이미지 추출
        List<String> imageUrls = extractImageUrls(postDTO.getContent());

        // 2. 썸네일은 제외하고 저장
        int MAX_IMAGES = 10;
        int count = 0;

        for (String url : imageUrls) {
            if (count >= MAX_IMAGES) break;

            PostImage image = PostImage.builder()
                    .post(post)
                    .imageUrl(url)
                    .build();

            postImageRepository.save(image);
            count++;
        }

        return pid;
    }

    private List<String> extractImageUrls(String html) {
        List<String> result = new ArrayList<>();
        Pattern pattern = Pattern.compile("<img[^>]+src=[\"']?([^\"'>]+)[\"']?");
        Matcher matcher = pattern.matcher(html);

        while (matcher.find()) {
            result.add(matcher.group(1));
        }

        return result;
    }

    private String extractThumbnailUrl(String html) {
        Pattern imgTagPattern = Pattern.compile("<img[^>]+>", Pattern.CASE_INSENSITIVE);
        Matcher imgTagMatcher = imgTagPattern.matcher(html);

        while (imgTagMatcher.find()) {
            String imgTag = imgTagMatcher.group();

            if (imgTag.contains("thumbnail-selected")) {
                Pattern srcPattern = Pattern.compile("src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
                Matcher srcMatcher = srcPattern.matcher(imgTag);

                if (srcMatcher.find()) {
                    return srcMatcher.group(1);
                }
            }
        }
        return null;
    }

    @Transactional
    public String deletePost(Long pid, String currentUid) {
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시글이 존재하지 않습니다."));

        if (!post.getWriter().getUId().equals(currentUid)) {
            throw new AccessDeniedException("삭제 권한이 없습니다.");
        }

        postRepository.delete(post);

        return post.getCategory().getCommunity().getGame().getAppid();
    }
}
