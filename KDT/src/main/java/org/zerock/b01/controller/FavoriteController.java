package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.catalina.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.b01.domain.*;
import org.zerock.b01.repository.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/favorite")
public class FavoriteController {
    private final FavoriteRepository favoriteRepository;
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final PostRepository postRepository;
    private final CommunityUserRepository communityUserRepository;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/list")
    public String list(Model model,
                       Principal principal,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size) {

        String userId = principal.getName();

        // 현재 로그인 유저
        UserBy user = userByRepository.findByUId(userId)
                .orElseThrow(() -> new RuntimeException("유저 없음"));

        // ===== 운영 중인 커뮤니티(페이징 X) =====
        List<Community> managedCommunities = communityRepository.findByOperator(userId);

        // 내 운영 권한 맵 (커뮤니티ID -> MANAGER/SUB_MANAGER)
        Map<Long, CommunityUserType> myRoleMap = managedCommunities.stream()
                .map(c -> communityUserRepository.findByCommunityAndUser(c, user)
                        .orElseThrow(() -> new RuntimeException("권한 정보 없음")))
                .collect(Collectors.toMap(
                        cu -> cu.getCommunity().getCId(),
                        CommunityUser::getType
                ));

        // ===== 즐겨찾기 =====
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "regDate"));
        Page<Favorite> favoritesPage = favoriteRepository.findByUser(user, pageable);

        // ===== 집계 맵 (표시용) =====
        List<Object[]> favoriteCountData = favoriteRepository.getFavoriteCountsGroupedByCommunity();
        Map<Long, Long> favoriteCountMap = favoriteCountData.stream()
                .collect(Collectors.toMap(obj -> (Long) obj[0], obj -> (Long) obj[1]));

        List<Object[]> postCountData = postRepository.getPostCountsGroupedByCommunity();
        Map<Long, Long> postCountMap = postCountData.stream()
                .collect(Collectors.toMap(obj -> (Long) obj[0], obj -> (Long) obj[1]));

        // ===== 모델 바인딩 =====
        model.addAttribute("managedCommunities", managedCommunities);
        model.addAttribute("managedCommunitiesSize", managedCommunities.size());
        model.addAttribute("myRoleMap", myRoleMap);

        model.addAttribute("favorites", favoritesPage.getContent());            // 현재 페이지 아이템
        model.addAttribute("favoritesSize", favoritesPage.getTotalElements());  // 총 건수
        model.addAttribute("favoriteCountMap", favoriteCountMap);
        model.addAttribute("postCountMap", postCountMap);

        model.addAttribute("currentPage", favoritesPage.getNumber() + 1);
        model.addAttribute("totalPages", favoritesPage.getTotalPages());

        return "favorite/list";
    }
}
