package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.domain.*;
import org.zerock.b01.repository.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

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

    // 커뮤니티 게시판
    @GetMapping("/list/{appid}")
    public String viewCommunity(@PathVariable("appid") String appid, Principal principal, Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        // 커뮤니티 찾기
        Optional<Community> communityOpt = communityRepository.findByGame(game);
        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(community);

        // 로그인 유저 : 커뮤니티 즐겨찾기 등록 여부
        boolean isFavorite = false;

        if (principal != null) {
            UserBy user = userByRepository.findById(principal.getName())
                    .orElseThrow(() -> new RuntimeException("유저 없음"));

            isFavorite = favoriteRepository.existsByUserAndCommunity(user, community);
        }

        model.addAttribute("community", community);
        model.addAttribute("categories", categories);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("game", game);

        return "community/list";
    }

    // [매니저 전용] 커뮤니티 관리 메뉴
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/menu/{appid}")
    public String menu(@PathVariable("appid") String appid, Principal principal, Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        // 커뮤니티 찾기
        Optional<Community> communityOpt = communityRepository.findByGame(game);
        if (communityOpt.isEmpty()) {
            return "redirect:/error/404";
        }

        Community community = communityOpt.get();

        // 카테고리 가져오기
        List<Category> categories = categoryRepository.findByCommunityOrderBySortOrderAsc(community);

        // 권한 확인
        if (!community.getCreator().getUId().equals(principal.getName())) {
            return "redirect:/error/forbidden"; // 접근 거부 페이지로 이동
        }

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
            return "redirect:/error/forbidden"; // 접근 거부 페이지로 이동
        }

        // 즐겨찾기 유저 목록 가져오기
        List<Favorite> favoriteList = favoriteRepository.findByCommunity(community);

        model.addAttribute("favoriteList", favoriteList);
        model.addAttribute("appid", community.getGame().getAppid());

        return "community/favorite";
    }

    @GetMapping("/read")
    public void read() {
        log.info("read");
    }

    @GetMapping("/reply")
    public void reply() {
        log.info("reply");
    }

    @GetMapping("/write")
    public void write() {
        log.info("write");
    }

}
