package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.catalina.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public String list(Model model, Principal principal) { // 즐겨찾기 목록

        log.info("list");
        String userId = principal.getName();

        // 현재 로그인한 유저 정보
        UserBy user = userByRepository.findByUId(userId)
                .orElseThrow(() -> new RuntimeException("유저 없음"));

        // 즐겨찾기 목록
        List<Favorite> favoriteList = favoriteRepository.findByUser(user);

        // 운영 중인 커뮤니티 목록
        List<Community> managedCommunities = communityRepository.findByOperator(principal.getName());
        // 커뮤니티 ID → 내 권한 (MANAGER or SUB_MANAGER)
        Map<Long, CommunityUserType> myRoleMap = managedCommunities.stream()
                .map(c -> communityUserRepository.findByCommunityAndUser(c, user)
                        .orElseThrow(() -> new RuntimeException("권한 정보 없음")))
                .collect(Collectors.toMap(
                        cu -> cu.getCommunity().getCId(),
                        CommunityUser::getType
                ));

        // 각 커뮤니티 즐겨찾기 수
        List<Object[]> favoriteCountData = favoriteRepository.getFavoriteCountsGroupedByCommunity();
        Map<Long, Long> favoriteCountMap = favoriteCountData.stream()
                .collect(Collectors.toMap(
                        obj -> (Long) obj[0],
                        obj -> (Long) obj[1]
                ));

        // 각 커뮤니티별 게시글 수
        List<Object[]> postCountData = postRepository.getPostCountsGroupedByCommunity();
        Map<Long, Long> postCountMap = postCountData.stream()
                .collect(Collectors.toMap(
                        obj -> (Long) obj[0],
                        obj -> (Long) obj[1]
                ));

        model.addAttribute("postCountMap", postCountMap);
        model.addAttribute("myRoleMap", myRoleMap);

        model.addAttribute("favorites", favoriteList);
        model.addAttribute("favoriteCountMap", favoriteCountMap);
        model.addAttribute("favoritesSize", favoriteList.size());
        model.addAttribute("managedCommunities", managedCommunities);
        model.addAttribute("managedCommunitiesSize", managedCommunities.size());

        return "favorite/list";
    }
}
