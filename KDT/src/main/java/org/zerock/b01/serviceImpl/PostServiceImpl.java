package org.zerock.b01.serviceImpl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import groovy.util.logging.Log4j2;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.zerock.b01.domain.*;

import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.dto.PostReadDTO;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommunityUserService;
import org.zerock.b01.service.PostService;
import org.zerock.b01.service.TimeService;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private static final Logger log = LogManager.getLogger(PostServiceImpl.class);
    private final UserByRepository userByRepository;
    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;

    private final CommentRecommendRepository commentRecommendRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final PostReportRepository postReportRepository;

    private final PostImageRepository postImageRepository;
    private final CommunityUserRepository communityUserRepository;
    private final CommunityUserService communityUserService;

    private static final int MAX_PINNED = 8;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm");

    @Override
    @Transactional
    public Long create(PostDTO postDTO, String writerId) {
        UserBy writer = userByRepository.findById(writerId)
                .orElseThrow(() -> new IllegalArgumentException("[write] 존재하지 않는 사용자입니다."));
        Category category = categoryRepository.findById(postDTO.getCaId())
                .orElseThrow(() -> new IllegalArgumentException("[write] 존재하지 않는 카테고리입니다."));

        String thumbnailUrl = extractThumbnailUrl(postDTO.getContent());
        writer.calculate("post", 0, "add");

        Long pid = null;

        log.info("thumbnailUrl: {}", thumbnailUrl);

        // 매니저/부매니저만 필독/고정 허용
        boolean isManagerOrSub = communityUserService.hasManagerRole(category.getCommunity().getCId(), writer.getUId());
        adjustImportantAndPinnedIfNeeded(postDTO, category, isManagerOrSub);

        Post post = Post.builder()
                .writer(writer)
                .category(category)
                .title(postDTO.getTitle())
                .content(postDTO.getContent())
                .thumbnailUrl(thumbnailUrl)
                .visibility(Visibility.PUBLIC)
                .viewCount(0)
                .build();

        // 고정 / 필독 여부 저장
        if (isManagerOrSub) {
            post.setImportant(postDTO.isImportant());
            post.setPinned(postDTO.isPinned());
        }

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

    @Override
    @Transactional
    public void update(Long pid, PostDTO postDTO, String writerId) {
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글"));

        log.info("edit postDTO: {}", postDTO.toString());

        if (!post.getWriter().getUId().equals(writerId)) {
            throw new AccessDeniedException("작성자만 수정할 수 있습니다.");
        }

        Category category = categoryRepository.findById(postDTO.getCaId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리"));

        postDTO.setCategory(category);
        postDTO.setThumbnailUrl(extractThumbnailUrl(postDTO.getContent()));

        post.edit(postDTO);

        // 매니저/부매니저만 필독/고정 허용
        boolean isManagerOrSub = communityUserService.hasManagerRole(category.getCommunity().getCId(), post.getWriter().getUId());
        adjustImportantAndPinnedIfNeeded(postDTO, category, isManagerOrSub);

        // 고정 / 필독 여부 저장
        if (isManagerOrSub) {
            post.setImportant(postDTO.isImportant());
            post.setPinned(postDTO.isPinned());
        }

        // 1. 기존 이미지 URL 목록 (DB에 저장된)
        List<String> existingImageUrls = post.getImages().stream()
                .map(PostImage::getImageUrl)
                .toList();

        // 2. 현재 본문에서 사용된 이미지 URL
        List<String> currentImageUrls = extractImageUrls(postDTO.getContent());

        // 3. 삭제된 이미지 URL 추출 (기존 - 현재)
        List<String> deletedUrls = existingImageUrls.stream()
                .filter(url -> !currentImageUrls.contains(url))
                .toList();

        // 4. 삭제 대상 PostImage만 필터링
        List<PostImage> toRemove = post.getImages().stream()
                .filter(img -> deletedUrls.contains(img.getImageUrl()))
                .toList();

        // 5. 삭제 대상 제거 (orphanRemoval 자동 적용)
        post.getImages().removeAll(toRemove);

        // 6. 현재 이미지 중 DB에 없는 새 이미지만 추가
        List<String> alreadyRegistered = post.getImages().stream()
                .map(PostImage::getImageUrl)
                .toList();

        List<PostImage> toAdd = currentImageUrls.stream()
                .filter(url -> !alreadyRegistered.contains(url))
                .map(url -> PostImage.builder().post(post).imageUrl(url).build())
                .toList();

        post.getImages().addAll(toAdd);

    }

    @Transactional
    public void adjustImportantAndPinnedIfNeeded(PostDTO postDTO, Category category, boolean isManagerOrSub) {
        Community community = category.getCommunity();

        if (!isManagerOrSub) {
            return;
        }

        if (postDTO.isImportant()) {
            postRepository.findByCommunityAndIsImportantTrue(community)
                    .ifPresent(oldImportant -> {
                        oldImportant.setImportant(false);
                        postRepository.save(oldImportant);
                    });
        }

        if (postDTO.isPinned()) {
            List<Post> pinnedList = postRepository.findByCommunityAndIsPinnedTrue(community);
            if (pinnedList.size() >= MAX_PINNED) {
                Post oldest = pinnedList.get(MAX_PINNED-1);
                oldest.setPinned(false);
                postRepository.save(oldest);
            }
        }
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
        // 1) 게시글 로딩 (권한/리다이렉트용 appid 확보)
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시글이 존재하지 않습니다."));

        String appid = post.getCategory().getCommunity().getGame().getAppid();

        // 2) 권한 체크 (작성자 또는 커뮤니티 매니저/부매니저)
        boolean isWriter = post.getWriter().getUId().equals(currentUid);

        Community community = post.getCategory().getCommunity();
        UserBy user = userByRepository.findById(currentUid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        boolean isManagerOrSub = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER
                        || cu.getType() == CommunityUserType.SUB_MANAGER)
                .orElse(false);

        if (!isWriter && !isManagerOrSub) {
            throw new AccessDeniedException("삭제 권한이 없습니다.");
        }

        // 3) 자식부터 순서대로 삭제
        commentRecommendRepository.deleteByPostPid(pid);
        commentRepository.deleteByPostPid(pid);
        postLikeRepository.deleteByPostPid(pid);
        postReportRepository.deleteByPostPid(pid);

        // 4) 사용자 통계(네 로직대로 유지)
        user.calculate("post", 0, "sub");

        // 5) 마지막으로 Post 삭제
        postRepository.delete(post);
        // 또는 postRepository.deleteById(pid); // 동일 효과

        // 6) 로그 & 리다이렉트용 appid 반환
        log.info("[{}] deletePost: 게시글 및 연관 데이터 삭제 완료.", pid);
        return appid;
    }

    public PageResponseDTO<PostDTO> getPagedPosts(Long cid, PageRequestDTO pageRequestDTO) {
        Pageable pageable = pageRequestDTO.getBase0Pageable();

        log.info("pageable: {}", pageable);

        Page<Post> pageResult = postRepository.findByCommunityIdPaged(cid, pageable);

        log.info("list data(getPagedPosts): {}", pageResult.getContent());

        List<PostDTO> dtoList = pageResult.getContent().stream()
                .map(post -> PostDTO.builder()
                        .pId(post.getPid())
                        .title(post.getTitle())
                        .writer(post.getWriter())
                        .viewCount(post.getViewCount())
                        .category(post.getCategory())
                        .modDate(post.getModDate())
                        .build()
                )
                .collect(Collectors.toList());

        log.info("list data(dtoList): {}", dtoList);

        return PageResponseDTO.<PostDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(dtoList)
                .total((int) pageResult.getTotalElements())
                .build();
    }

    public List<PostDTO> getPostByUId(String uId) {
        return postRepository.findPostsByUIdAtDate(uId).stream()
                .map(post -> PostDTO.builder()
                        .pId(post.getPid())
                        .title(post.getTitle())
                        .viewCount(post.getViewCount())
                        .regDate(post.getRegDate())
                        .modDate(post.getModDate())
                        .timeAgo(TimeService.calculateTimeAgo(post.getRegDate()))
                        .build()
                )
                .toList();
    }

    // 읽기 페이지 DTO 반환
    @Transactional(readOnly = true)
    @Override
    public PostReadDTO getReadDto(Long pid, String currentUserId) {
        Post post = postRepository.findDetailByPid(pid)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 존재하지 않습니다. pid=" + pid));

        return toReadDto(post, currentUserId);

//        var writer = p.getWriter();
//        var category = p.getCategory();
//        var community = category.getCommunity();
//        var game = community.getGame();
//
//        boolean mine = (currentUserId != null) && currentUserId.equals(writer.getUId());
//        // 매니저/부매니저 여부는 네 권한 로직에 맞게 주입(예: Security/별도 조회)
//        boolean managerOrSub = false;
//
//        return PostReadDTO.builder()
//                .pid(p.getPid())
//                .title(p.getTitle())
//                .contentHtml(p.getContent())
//                .contentText(stripHtml(p.getContent()))
//                .createdDate(p.getRegDate() != null ? p.getRegDate().format(FMT) : "")
//                .viewCount(p.getViewCount())
//                .pinned(p.isPinned())
//                .important(p.isImportant())
//                .modified(p.getModDate().isAfter(p.getRegDate()))
//
//                .writerId(writer.getUId())
//                .writerName(writer.getUName())
//                .writerProfileUrl(writer.getUrl() != null ? writer.getUrl()
//                        : "https://cdn-icons-png.flaticon.com/512/149/149071.png")
//
//                .caId(category.getCaId())
//                .categoryName(category.getCaName())
//                .cId(community.getCId())
//                .communityName(safe(community.getName())) // 커뮤니티에 name이 없으면 제거
//                .appid(game.getAppid() != null ? game.getAppid() : null)
//                .gameTitle(game.getName())
//
//                .mine(mine)
//                .managerOrSub(managerOrSub)
//                .build();
    }

    private static String stripHtml(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]*>", "");
    }

    private static String safe(String s) { return s == null ? "" : s; }

    // (pid + sessionId) 기준 3초 디바운스
    private final Cache<String, Boolean> viewDebounceCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(3))
            .maximumSize(100_000)
            .build();

    @Override
    @Transactional
    public PostReadDTO getReadDtoWithViewCount(Long pid, String currentUserId) {
        HttpServletRequest req = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String sessionId = req.getSession(true).getId();
        String key = pid + "::" + sessionId;

        // 3초 내에 동일 세션에서 같은 글이면 무시
        Boolean hit = viewDebounceCache.getIfPresent(key);
        if (hit == null) {
            // 최초 1회만 카운트
            postRepository.incrementViewCount(pid);
            viewDebounceCache.put(key, Boolean.TRUE);
            log.debug("view++ pid={}, session={}", pid, sessionId);
        } else {
            log.debug("skip view (debounced) pid={}, session={}", pid, sessionId);
        }

        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글 없음. pid=" + pid));

        return toReadDto(post, currentUserId);
    }

    private PostReadDTO toReadDto(Post p, String currentUserId) {
        // TODO: 기존 매핑 그대로
        var writer = p.getWriter();
        var category = p.getCategory();
        var community = category.getCommunity();
        var game = community.getGame();

        boolean mine = (currentUserId != null) && currentUserId.equals(writer.getUId());
        // 매니저/부매니저 여부는 네 권한 로직에 맞게 주입(예: Security/별도 조회)
        boolean managerOrSub = false;

        return PostReadDTO.builder()
                .pid(p.getPid())
                .title(p.getTitle())
                .contentHtml(p.getContent())
                .contentText(stripHtml(p.getContent()))
                .createdDate(p.getRegDate() != null ? p.getRegDate().format(FMT) : "")
                .viewCount(p.getViewCount())
                .pinned(p.isPinned())
                .important(p.isImportant())
                .modified(p.getModDate().isAfter(p.getRegDate()))

                .writerId(writer.getUId())
                .writerName(writer.getUName())
                .writerProfileUrl(writer.getUrl() != null ? writer.getUrl()
                        : "https://cdn-icons-png.flaticon.com/512/149/149071.png")

                .caId(category.getCaId())
                .categoryName(category.getCaName())
                .cId(community.getCId())
                .communityName(safe(community.getName())) // 커뮤니티에 name이 없으면 제거
                .appid(game.getAppid() != null ? game.getAppid() : null)
                .gameTitle(game.getName())

                .mine(mine)
                .managerOrSub(managerOrSub)
                .build();
    }

}
