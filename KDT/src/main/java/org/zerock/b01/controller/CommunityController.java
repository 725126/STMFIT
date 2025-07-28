package org.zerock.b01.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommentService;
import org.zerock.b01.service.CommunityUserService;
import org.zerock.b01.service.PostService;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/community")
public class CommunityController {

    private final CommunityRepository communityRepository;
    private final CategoryRepository categoryRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserByRepository userByRepository;
    private final GameRepository gameRepository;
    private final CommunityUserRepository communityUserRepository;
    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final CommentRecommendRepository commentRecommendRepository;
    private final CommunityUserService communityUserService;
    private final CommentService commentService;

    // 커뮤니티 게시판
    @GetMapping("/list/{appid}")
    public String viewCommunity(@PathVariable("appid") String appid, Principal principal,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "12") int size,
                                @RequestParam(required = false) String category,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false, defaultValue = "content") String dataType,
                                Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        // 커뮤니티 찾기
        Optional<Community> communityOpt = communityRepository.findByGame(game);
        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 차단 유저 접근 방지
        if (principal != null) {
            String userId = principal.getName();

            CommunityUserType userType = communityUserService.getUserType(community.getCId(), userId);

            if (userType == CommunityUserType.BLOCKED) {
                log.warn("차단된 유저 접근 시도: 커뮤니티 ID = {}, 유저 ID = {}", community.getCId(), userId);
                return "redirect:/error/forbidden";
            }
        }

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(community);

        // 로그인 유저 : 커뮤니티 즐겨찾기 등록 여부
        boolean isFavorite = false;

        if (principal != null) {
            UserBy user = userByRepository.findById(principal.getName())
                    .orElseThrow(() -> new RuntimeException("유저 없음"));

            isFavorite = favoriteRepository.existsByUserAndCommunity(user, community);
        }

        // 게시글 데이터 가져오기
        // 카테고리 필터링
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts;

        if (keyword != null && !keyword.isBlank()) {
            // 🔍 검색 + 카테고리 동시 필터링
            if (category == null || category.equals("전체")) {
                switch (dataType) {
                    case "title":
                        posts = postRepository.findByCategory_CommunityAndTitleContaining(community, keyword, pageable);
                        break;
                    case "writer":
                        posts = postRepository.findByCommunityAndWriterNameContaining(community, keyword, pageable);
                        break;
                    case "content":
                    default:
                        posts = postRepository.findByCommunityAndTitleOrContentContaining(community, keyword, pageable);
                }
            } else {
                // 🔍 검색 + 카테고리 필터링
                switch (dataType) {
                    case "title":
                        posts = postRepository.findByCommunityAndCategoryNameAndTitleContaining(community, category, keyword, pageable);
                        break;
                    case "writer":
                        posts = postRepository.findByCommunityAndCategoryNameAndWriterNameContaining(community, category, keyword, pageable);
                        break;
                    case "content":
                    default:
                        posts = postRepository.findByCommunityAndCategoryNameAndTitleOrContentContaining(community, category, keyword, pageable);
                }
            }
        } else {
            // 🔄 검색 없을 때 기존 카테고리 필터 유지
            if (category == null || category.equals("전체")) {
                posts = postRepository.findByCommunityIdPaged(community.getCId(), pageable);
            } else {
                posts = postRepository.findByCommunityAndCategoryNamePaged(community, category, pageable);
            }
        }

        List<Post> postList = posts.getContent();
        // 각 게시글 별 댓글 수 집계
        Map<Long, Long> commentCountMap = commentRepository.countByPostIds(
                postList.stream().map(Post::getPid).toList()
        ).stream().collect(Collectors.toMap(
                obj -> (Long) obj[0],
                obj -> (Long) obj[1]
        ));

        // 각 게시글 별 좋아요 수 집계
        Map<Long, Long> likeCountMap = postLikeRepository.countByPostIds(
                postList.stream().map(Post::getPid).toList()
        ).stream().collect(Collectors.toMap(
                obj -> (Long) obj[0],
                obj -> (Long) obj[1]
        ));

        model.addAttribute("commentCountMap", commentCountMap);
        model.addAttribute("likeCountMap", likeCountMap);
        model.addAttribute("posts", posts);

        log.info("list data: {}", posts);

        model.addAttribute("currentPage", posts.getNumber() + 1);
        model.addAttribute("totalPages", posts.getTotalPages());
        model.addAttribute("currentCategory", category);

        model.addAttribute("community", community);
        model.addAttribute("categories", categories);
        model.addAttribute("posts", posts);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("game", game);
        model.addAttribute("keyword", keyword);
        model.addAttribute("dataType", dataType);

        return "community/list";
    }

    // [매니저 전용] 커뮤니티 관리 메뉴
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/menu/{appid}")
    public String menu(@PathVariable("appid") String appid, Principal principal, Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        // 커뮤니티 찾기
        Community community = communityRepository.findByGame(game)
                .orElseThrow(() -> new IllegalArgumentException("커뮤니티 없음"));

        // 현재 로그인한 유저 정보
        String currentUid = principal.getName();
        UserBy user = userByRepository.findById(currentUid)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        // 권한 확인
        boolean isManager = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER)
                .orElse(false);

        if (!isManager) {
            return "redirect:/error/forbidden";
        }

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(community);

        model.addAttribute("community", community);
        model.addAttribute("game", game);
        model.addAttribute("categories", categories);

        return "community/menu";
    }

    // [매니저 전용] 관리 메뉴 > 즐겨찾기한 유저
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/favorite/{cid}")
    public String favorite(@PathVariable("cid") Long cid, Principal principal, Model model) {
        // 커뮤니티 찾기
        Optional<Community> communityOpt = communityRepository.findById(cid);

        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 권한 확인
        if (!community.getCreator().getUId().equals(principal.getName())) {
            return "redirect:/error/forbidden"; // 접근 거부
        }

        // 즐겨찾기 유저 목록 가져오기
        List<Favorite> allFavorites = favoriteRepository.findByCommunity(community);

        // 차단 목록 조회
        Set<String> blockedUserIds = communityUserRepository.findAllByCommunity(community).stream()
                .filter(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        // 차단되지 않은 유저만 필터링
        List<Favorite> filteredFavorites = allFavorites.stream()
                .filter(fav -> !blockedUserIds.contains(fav.getUser().getUId()))
                .toList();

        model.addAttribute("favoriteList", filteredFavorites);
        model.addAttribute("community", community);
        model.addAttribute("appid", community.getGame().getAppid());

        return "community/favorite";
    }

    // [매니저 전용] 관리 메뉴 > 차단 유저 목록 보기
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/block/{cid}")
    public String blockList(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Optional<Community> communityOpt = communityRepository.findById(cid);

        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 권한 확인
        if (!community.getCreator().getUId().equals(principal.getName())) {
            return "redirect:/error/forbidden"; // 접근 거부
        }

        // 차단된 유저 목록 조회
        List<CommunityUser> blockedList = communityUserRepository.findByCommunityAndType(community, CommunityUserType.BLOCKED);

        log.info("blockedList: {}", blockedList);

        model.addAttribute("blockedList", blockedList);
        model.addAttribute("community", community);
        model.addAttribute("appid", community.getGame().getAppid());

        return "community/block";
    }

    @GetMapping("/delegate/{cid}")
    @PreAuthorize("isAuthenticated()")
    public String delegate(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티 없음"));

        // 권한 확인
        String uid = principal.getName();
        UserBy user = userByRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        boolean isManager = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER)
                .orElse(false);

        if (!isManager) {
            return "redirect:/error/forbidden";
        }

        List<CommunityUser> allUsers = communityUserRepository.findAllByCommunity(community);

        // 권한별로 분류
        CommunityUser manager = allUsers.stream()
                .filter(cu -> cu.getType() == CommunityUserType.MANAGER)
                .findFirst()
                .orElseThrow();

        List<CommunityUser> subManagers = allUsers.stream()
                .filter(cu -> cu.getType() == CommunityUserType.SUB_MANAGER)
                .toList();

        List<String> assignedUserIds = allUsers.stream()
                .map(cu -> cu.getUser().getUId())
                .toList();

        log.info("assignedUserIds: {}", assignedUserIds);

        // 일반 회원 목록: 커뮤니티 전체 즐겨찾기 유저 중 아직 역할 없는 애들
        List<Favorite> favorites = favoriteRepository.findByCommunity(community);

        for (Favorite fav : favorites) {
            UserBy temp = fav.getUser();
            if (temp == null) {
                log.warn("⚠️ Favorite에 연결된 user가 null임!");
                continue;
            }
            String userId = temp.getUId();
            boolean isExcluded = assignedUserIds.contains(userId);
            log.info("⭐ Favorite 유저 = {}, 제외대상인가? {}", userId, isExcluded);
        }


        List<UserBy> generalMembers = favorites.stream()
                .map(Favorite::getUser)
                .filter(userBy -> userBy != null && assignedUserIds.stream().noneMatch(id -> id.equalsIgnoreCase(userBy.getUId())))
                .toList();


        log.info("favoriteList: {}", favorites);
        log.info("generalMembers: {}", generalMembers);

        model.addAttribute("community", community);
        model.addAttribute("manager", manager);
        model.addAttribute("subManagers", subManagers);
        model.addAttribute("generalMembers", generalMembers);


        return "community/delegate";
    }

    @GetMapping("/read/myPost/{uId}")
    public String myPost(@PathVariable("uId") String uId) {
        String pId = postRepository.findByUIdForPId(uId);
        log.info("글쓰기번호 {}", pId);
        return "redirect:/community/read/" + pId;
    }

    @GetMapping("/read/findMyPost/{postId}")
    public String findMyPost(@PathVariable("postId") Long postId) {
        log.info("포스트아이디 {}", postId);
        return "redirect:/community/read/" + postId;
    }

    @GetMapping("/read")
    public void read() {
        log.info("read");
    }

    @GetMapping("/reply")
    public void reply() {

        log.info("reply");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/write/{cid}")
    public String write(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Optional<Community> communityOpt = communityRepository.findById(cid);

        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(community);

        model.addAttribute("community", community);
        model.addAttribute("categories", categories);

        return "community/write";
    }

    @Transactional
    @GetMapping("/read/{pid}")
    public String read(@PathVariable("pid") Long pid, Principal principal, Model model) {
        postRepository.incrementViewCount(pid);
        Optional<Post> postOpt = postRepository.findById(pid);

        if (postOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Post post = postOpt.get();

        List<CommentDTO> comments = commentService.getCommentsForPost(pid, 0, 12);

        int totalComments = commentRepository.countVisibleByPostId(pid);
        int lastPage = totalComments / 12;
        if (totalComments % 12 > 0) {
            lastPage++;
        }


        String lastPageUrl = "/community/comment/" + pid + "?page=" + (lastPage - 1) + "&scroll=last";

        log.info("lastPageUrl: {}", lastPageUrl);

        model.addAttribute("lastPageUrl", lastPageUrl);
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("isReadPage", true);

        // ✅ 로그인한 유저가 추천한 댓글 ID 맵 구성
        if (principal != null) {
            String userId = principal.getName();
            UserBy user = userByRepository.findById(userId).orElse(null);

            if (user != null) {
                List<Long> commentIds = comments.stream().map(CommentDTO::getCommentId).toList();
                List<CommentRecommend> recommends = commentRecommendRepository.findByUserAndComment_CoIdIn(user, commentIds);
                Set<Long> recommendedCommentIds = recommends.stream()
                        .map(r -> r.getComment().getCoId())
                        .collect(Collectors.toSet());

                model.addAttribute("recommendedCommentIds", recommendedCommentIds);
            }
        }

        return "community/read";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/edit/{pid}")
    public String edit(@PathVariable("pid") Long pid, Principal principal, Model model) {
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 존재하지 않습니다."));
        if (principal != null) {
            if (!post.getWriter().getUId().equals(principal.getName())) {
                return "redirect:/error/forbidden";
            }
        }

        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(post.getCategory().getCommunity());

        List<String> imageUrls = post.getImages().stream()
                .map(PostImage::getImageUrl)
                .toList();

        model.addAttribute("existingImageUrls", imageUrls);
        model.addAttribute("post", post);
        model.addAttribute("categories", categories);
        model.addAttribute("community", post.getCategory().getCommunity());

        return "community/edit";
    }

    @GetMapping("/comment/{pid}")
    public String comment(@PathVariable("pid") Long pid, Principal principal,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "12") int size,
                          @RequestParam(defaultValue = "oldest") String sort,
                          Model model) {
        Optional<Post> postOpt = postRepository.findById(pid);

        if (postOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        // 댓글 데이터 가져오기
        Sort sortOption = sort.equals("latest") ? Sort.by(Sort.Direction.DESC, "regDate") : Sort.by(Sort.Direction.ASC, "regDate");
        Pageable pageable = PageRequest.of(page, size, sortOption);
        Page<Comment> comments = commentRepository.findPagedByPostId(pid, pageable);

        log.info("comments data: {}", comments);

        model.addAttribute("currentPage", comments.getNumber() + 1);
        model.addAttribute("totalPages", comments.getTotalPages());

        Post post = postOpt.get();
        int totalComments = commentRepository.countVisibleByPostId(pid);
        model.addAttribute("totalComments", totalComments);

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("currentSort", sort);

        // ✅ 로그인한 유저가 추천한 댓글 ID 맵 구성
        if (principal != null) {
            String userId = principal.getName();
            UserBy user = userByRepository.findById(userId).orElse(null);

            if (user != null) {
                List<Long> commentIds = comments.stream().map(Comment::getCoId).toList();
                List<CommentRecommend> recommends = commentRecommendRepository.findByUserAndComment_CoIdIn(user, commentIds);
                Set<Long> recommendedCommentIds = recommends.stream()
                        .map(r -> r.getComment().getCoId())
                        .collect(Collectors.toSet());

                model.addAttribute("recommendedCommentIds", recommendedCommentIds);
            }
        }

        return "community/comment";
    }

}
