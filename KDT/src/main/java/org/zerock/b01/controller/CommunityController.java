package org.zerock.b01.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommentService;
import org.zerock.b01.service.CommunityUserService;
import org.zerock.b01.service.PostService;

import java.security.Principal;
import java.util.*;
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
    private final PostService postService;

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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 게임"));

        // 커뮤니티 찾기
        Community community = communityRepository.findByGame(game)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findPublicCategoriesByCommunity(community);

        // 로그인 유저 정보 조회
        boolean isFavorite = false;

        // 차단 유저 접근 방지
        if (principal != null) {
            String userId = principal.getName();

            CommunityUserType userType = communityUserService.getUserType(community.getCId(), userId);

            if (userType == CommunityUserType.BLOCKED) {
                log.warn("차단된 유저 접근 시도: 커뮤니티 ID = {}, 유저 ID = {}", community.getCId(), userId);
                return "redirect:/error/forbidden";
            }

            UserBy user = userByRepository.findById(principal.getName())
                    .orElseThrow(() -> new RuntimeException("유저 없음"));

            // 커뮤니티 즐겨찾기 등록 여부 조회
            isFavorite = favoriteRepository.existsByUserAndCommunity(user, community);

            // 로그인한 사용자 권한 조회
            boolean isManagerOrSub = communityUserRepository.findByCommunityAndUser(community, user)
                    .map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                    .orElse(false);

            // 페이지 접근한 사용자의 권한 확인하여 전송
            model.addAttribute("isManagerOrSub", isManagerOrSub);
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
                        posts = postRepository.findPublicByCommunityAndTitleContaining(community, keyword, pageable);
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

        // 필독 게시물
        Optional<Post> importantOpt = postRepository.findByCommunityAndIsImportantTrue(community);
        model.addAttribute("importantPost", importantOpt.orElse(null));

        // 고정 게시물
        List<Post> pinnedPosts = postRepository
                .findByCommunityAndIsPinnedTrue(community); // 혹은 8개
        // 1) HTML 태그 제거 + 요약 생성
        List<Map<String,Object>> pinnedSummaries = pinnedPosts.stream().map(p -> {
            String raw = p.getContent();
            // <…> 태그 전부 제거
            String plain = raw.replaceAll("<[^>]*>", "");
            // 최대 60자까지 잘라 말줄임
            String summary = plain.length() > 60
                    ? plain.substring(0, 60) + "…"
                    : plain;
            Map<String,Object> map = new HashMap<>();
            map.put("post", p);
            map.put("summary", summary);
            return map;
        }).toList();

        model.addAttribute("pinnedSummaries", pinnedSummaries);

        model.addAttribute("commentCountMap", commentCountMap);
        model.addAttribute("likeCountMap", likeCountMap);
        model.addAttribute("posts", posts);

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

    // 커뮤니티 정보
    @GetMapping("/{cId}/info")
    public String info(@PathVariable("cId") Long cId, Model model, Principal principal) {
        // 커뮤니티 찾기
        Community community = communityRepository.findById(cId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findPublicCategoriesByCommunity(community);

        // 로그인 유저 정보 조회
        boolean isFavorite = false;

        // 차단 유저 접근 방지
        if (principal != null) {
            String userId = principal.getName();
            CommunityUserType userType = communityUserService.getUserType(community.getCId(), userId);

            if (userType == CommunityUserType.BLOCKED) {
                log.warn("차단된 유저 접근 시도: 커뮤니티 ID = {}, 유저 ID = {}", community.getCId(), userId);
                return "redirect:/error/forbidden";
            }

            UserBy user = userByRepository.findById(principal.getName())
                    .orElseThrow(() -> new RuntimeException("유저 없음"));

            // 커뮤니티 즐겨찾기 등록 여부 조회
            isFavorite = favoriteRepository.existsByUserAndCommunity(user, community);
        }

        // ===== 집계 맵 (표시용) =====
        List<Object[]> favoriteCountData = favoriteRepository.getFavoriteCountsGroupedByCommunity();
        Map<Long, Long> favoriteCountMap = favoriteCountData.stream()
                .collect(Collectors.toMap(obj -> (Long) obj[0], obj -> (Long) obj[1]));

        List<Object[]> postCountData = postRepository.getPostCountsGroupedByCommunity();
        Map<Long, Long> postCountMap = postCountData.stream()
                .collect(Collectors.toMap(obj -> (Long) obj[0], obj -> (Long) obj[1]));

        List<CommunityUser> managers = communityUserRepository.findByCommunityAndType(community, CommunityUserType.MANAGER);

        model.addAttribute("community", community);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("favoriteCount", favoriteCountMap.getOrDefault(cId, 0L));
        model.addAttribute("postCount", postCountMap.getOrDefault(cId, 0L));
        model.addAttribute("categories", categories);
        model.addAttribute("managerName", managers.get(0).getUser().getUName());

        return "community/info";
    }

    // [매니저/부매니저 전용] 커뮤니티 관리 메뉴
    @GetMapping("/menu/{appid}")
    @PreAuthorize("isAuthenticated() and @authService.isManagerOrSubManagerByAppid(#appid, principal.name)")
    public String menu(@PathVariable("appid") String appid, Principal principal, Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 게임"));

        // 커뮤니티 찾기
        Community community = communityRepository.findByGame(game)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 로그인한 사용자 정보 조회
        String uid = principal.getName();

        UserBy user = userByRepository.findById(uid)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));


        boolean isManager = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER)
                .orElse(false);

        // 페이지 접근한 사용자의 권한 확인하여 전송
        model.addAttribute("isManager", isManager);

        // [PUBLIC] 카테고리 가져오기
        List<Category> categories = categoryRepository.findPublicCategoriesByCommunity(community);

        // [DELETED] 카테고리 가져오기
        List<Category> deletedCategories = categoryRepository.findDeleteCategoriesByCommunity(community);

        // [PENDING_RESTORE] 카테고리 가져오기
        List<Category> restoreCategories = categoryRepository.findRestoreCategoriesByCommunity(community);

        long hiddenCount = categoryRepository.countNonPublicByCommunityId(community.getCId());

        List<String> deletedCategoryNames = deletedCategories.stream()
                .map(Category::getCaName)
                .toList();

        model.addAttribute("deletedCategoryNames", deletedCategoryNames);
        model.addAttribute("community", community);
        model.addAttribute("game", game);
        model.addAttribute("categories", categories);
        model.addAttribute("deletedCategories", deletedCategories);
        model.addAttribute("restoreCategories", restoreCategories);
        model.addAttribute("hiddenCount", hiddenCount);
        return "community/menu/index";
    }

    // [매니저/부매니저 전용] 커뮤니티 관리 메뉴 > 일반 회원 목록
    @GetMapping("/favorite/{cid}")
    @PreAuthorize("isAuthenticated() and @authService.isManagerOrSubManager(#cid, principal.name)")
    public String favorite(@PathVariable("cid") Long cid, Principal principal, Model model) {
        // 커뮤니티 찾기
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 부매니저 명 수 가져오기
        long subManagerCount = communityUserRepository.countByCommunityAndType(community, CommunityUserType.SUB_MANAGER);
        model.addAttribute("subManagerCount", subManagerCount);

        model.addAttribute("community", community);
        model.addAttribute("appid", community.getGame().getAppid());

        return "community/menu/favorite";
    }

    // [매니저/부매니저 전용] 커뮤니티 관리 메뉴 > 차단 유저 목록 보기
    @GetMapping("/block/{cid}")
    @PreAuthorize("isAuthenticated() and @authService.isManagerOrSubManager(#cid, principal.name)")
    public String blockList(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 차단된 유저 목록 조회
        List<CommunityUser> blockedList = communityUserRepository.findByCommunityAndType(community, CommunityUserType.BLOCKED);

        log.info("blockedList: {}", blockedList);

        model.addAttribute("blockedList", blockedList);
        model.addAttribute("community", community);
        model.addAttribute("appid", community.getGame().getAppid());

        return "community/menu/block";
    }

    // [매니저 전용] 커뮤니티 관리 메뉴 > 관리자 목록
    @GetMapping("/delegate/{cid}")
    @PreAuthorize("isAuthenticated() and @authService.isManager(#cid, principal.name)")
    public String delegate(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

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

        return "community/menu/delegate";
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

    // 게시글 작성
    @GetMapping("/write/{cid}")
    @PreAuthorize("isAuthenticated() and @authService.isFavoriteAndNotBlocked(#cid, principal.name)")
    public String write(@PathVariable("cid") Long cid, Principal principal, Model model) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 커뮤니티 없음"));

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findPublicCategoriesByCommunity(community);

        CommunityUserType userType = communityUserService.getUserType(community.getCId(), principal.getName());
        boolean isManagerOrSub = userType == CommunityUserType.MANAGER || userType == CommunityUserType.SUB_MANAGER;

        model.addAttribute("isManagerOrSub", isManagerOrSub);

        model.addAttribute("community", community);
        model.addAttribute("categories", categories);

        return "community/write";
    }

    // 게시글 보기
    @GetMapping("/read/{pid}")
    public String read(@PathVariable("pid") Long pid, HttpServletRequest request, HttpServletResponse response, Principal principal, Model model) {
        // 1) 게시글 존재 여부 확인
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글 없음. pid=" + pid));

        // 현재 로그인한 유저 ID
        String currentUserId = (principal != null) ? principal.getName() : null;

        // 2) 가시성 체크
        if (!post.getVisibility().equals(Visibility.PUBLIC)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글 없음");
        }

        // 3) 작성자 차단 여부 (if 로그인한 유저 == 커뮤니티 운영자 → 차단 메뉴 띄움 여부 가리기 위함)
        boolean isWriterBlocked = communityUserRepository.findByCommunityAndUser(
                        post.getCategory().getCommunity(), post.getWriter()
                ).map(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .orElse(false);

        // 로그인 유저 정보 조회
        UserBy currentUser = null;
        if (principal != null) {
            currentUser = userByRepository.findById(currentUserId).orElse(null);

            if (currentUser != null) {
                // if 로그인한 유저 == 차단된 유저 → 접근 차단
                CommunityUserType userType = communityUserService.getUserType(post.getCategory().getCommunity().getCId(), currentUserId);
                if (userType == CommunityUserType.BLOCKED) {
                    return "redirect:/error/forbidden";
                }
            }
        }

        // 페이지에 넘길 게시글 정보
        PostReadDTO postReadDTO = postService.getReadDtoWithViewCount(pid, currentUserId);

        // 댓글 미리보기용 12개
        List<CommentDTO> comments = commentService.getCommentsForPost(pid, 0, 12);

        // 마지막 댓글 페이지 계산
        int totalComments = commentRepository.countVisibleByPostId(pid);
        int lastPage = totalComments / 12;
        if (totalComments % 12 > 0) {
            lastPage++;
        }

        // 마지막 댓글 페이지 URL
        String lastPageUrl = "/community/comment/" + pid + "?page=" + (lastPage - 1) + "&scroll=last";

        if(principal != null) {
            // 로그인한 유저가 추천한 댓글 ID 맵 구성
            List<Long> commentIds = comments.stream().map(CommentDTO::getCommentId).toList();
            List<CommentRecommend> recommends = commentRecommendRepository.findByUserAndComment_CoIdIn(currentUser, commentIds);
            Set<Long> recommendedCommentIds = recommends.stream()
                    .map(r -> r.getComment().getCoId())
                    .collect(Collectors.toSet());

            // 로그인한 사용자 권한 조회
            boolean isManagerOrSub = communityUserRepository.findByCommunityAndUser(post.getCategory().getCommunity(), currentUser)
                    .map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                    .orElse(false);

            // 페이지 접근한 사용자의 권한 확인하여 전송
            model.addAttribute("isManagerOrSub", isManagerOrSub);
            model.addAttribute("recommendedCommentIds", recommendedCommentIds);

            // 커뮤니티 즐겨찾기 등록 여부 조회
            boolean isFavorite = favoriteRepository.existsByUserAndCommunity(currentUser, post.getCategory().getCommunity());
            model.addAttribute("isFavorite", isFavorite);
        }

        // 댓글 작성자 → 관리자 여부 매핑
        Map<String, Boolean> commentWriterManagerMap = new HashMap<>();
        for (CommentDTO comment : comments) {
            boolean isCommentAuthorManager = communityUserRepository.findByCommunityAndUser(
                            post.getCategory().getCommunity(), UserBy.builder().uId(comment.getUserId()).build()
                    ).map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                    .orElse(false);

            commentWriterManagerMap.put(comment.getUserId(), isCommentAuthorManager);
        }

        // 댓글 작성자 → 차단된 사용자인지 여부 매핑용
        Set<String> blockedUserIds = communityUserRepository.findAllByCommunity(post.getCategory().getCommunity()).stream()
                .filter(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        // 게시글 작성자가 매니저 또는 부매니저인지 여부 판단
        boolean isWriterManagerOrSub = communityUserRepository.findByCommunityAndUser(
                        post.getCategory().getCommunity(), post.getWriter()
                ).map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                .orElse(false);


        log.info("post: {}", postReadDTO.toString());

        model.addAttribute("blockedUserIds", blockedUserIds);
        model.addAttribute("lastPageUrl", lastPageUrl);
        model.addAttribute("post", postReadDTO);
        model.addAttribute("comments", comments);
        model.addAttribute("isReadPage", true);
        model.addAttribute("isWriterManagerOrSub", isWriterManagerOrSub);
        model.addAttribute("isWriterBlocked", isWriterBlocked);
        // 댓글 작성자 역할 Map 전달
        model.addAttribute("commentWriterManagerMap", commentWriterManagerMap);

        return "community/read";
    }

    // 게시글 수정
    @GetMapping("/edit/{pid}")
    @PreAuthorize("isAuthenticated()")
    public String edit(@PathVariable("pid") Long pid, Principal principal, Model model) {
        // 게시글 존재 여부 확인
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글 없음. pid=" + pid));

        if (principal != null) {
            if (!post.getWriter().getUId().equals(principal.getName())) {
                return "redirect:/error/forbidden";
            }

            CommunityUserType userType = communityUserService.getUserType(post.getCategory().getCommunity().getCId(), principal.getName());
            boolean isManagerOrSub = userType == CommunityUserType.MANAGER || userType == CommunityUserType.SUB_MANAGER;

            model.addAttribute("isManagerOrSub", isManagerOrSub);
        }

        List<Category> categories = categoryRepository.findPublicCategoriesByCommunity(post.getCategory().getCommunity());

        List<String> imageUrls = post.getImages().stream()
                .map(PostImage::getImageUrl)
                .toList();

        model.addAttribute("existingImageUrls", imageUrls);
        model.addAttribute("post", post);
        model.addAttribute("categories", categories);
        model.addAttribute("community", post.getCategory().getCommunity());

        return "community/edit";
    }

    // 댓글 목록
    @GetMapping("/comment/{pid}")
    public String comment(@PathVariable("pid") Long pid, Principal principal,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "12") int size,
                          @RequestParam(defaultValue = "oldest") String sort,
                          Model model) {
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "해당 게시글 없음"));

        // 댓글 데이터 가져오기
        Sort sortOption = sort.equals("latest") ? Sort.by(Sort.Direction.DESC, "regDate") : Sort.by(Sort.Direction.ASC, "regDate");
        Pageable pageable = PageRequest.of(page, size, sortOption);
        Page<Comment> comments = commentRepository.findPagedByPostId(pid, pageable);

        // ✅ 댓글 작성자 → 관리자 여부 매핑
        Map<String, Boolean> commentWriterManagerMap = new HashMap<>();
        for (Comment comment : comments) {
            boolean isCommentAuthorManager = communityUserRepository.findByCommunityAndUser(
                            post.getCategory().getCommunity(), comment.getUser()
                    ).map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                    .orElse(false);

            commentWriterManagerMap.put(comment.getUser().getUId(), isCommentAuthorManager);
        }

        // 댓글 작성자 → 차단된 사용자인지 여부 매핑용
        Set<String> blockedUserIds = communityUserRepository.findAllByCommunity(post.getCategory().getCommunity()).stream()
                .filter(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        log.info("comments data: {}", comments);

        model.addAttribute("currentPage", comments.getNumber() + 1);
        model.addAttribute("totalPages", comments.getTotalPages());

        int totalComments = commentRepository.countVisibleByPostId(pid);
        model.addAttribute("totalComments", totalComments);

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("currentSort", sort);
        model.addAttribute("blockedUserIds", blockedUserIds);
        model.addAttribute("commentWriterManagerMap", commentWriterManagerMap);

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

                // 로그인한 사용자 권한 조회
                boolean isManagerOrSub = communityUserRepository.findByCommunityAndUser(post.getCategory().getCommunity(), user)
                        .map(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                        .orElse(false);

                // 페이지 접근한 사용자의 권한 확인하여 전송
                model.addAttribute("isManagerOrSub", isManagerOrSub);
                model.addAttribute("recommendedCommentIds", recommendedCommentIds);
            }
        }

        return "community/comment";
    }

    // 게시글 신고
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/report/{pid}")
    public String report(@PathVariable("pid") Long pid, Principal principal, Model model) {
        Post post = postRepository.findById(pid)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시글이 존재하지 않습니다."));

        PostReportViewDTO dto = PostReportViewDTO.from(post);
        model.addAttribute("post", dto);

        return "community/report";
    }
}


