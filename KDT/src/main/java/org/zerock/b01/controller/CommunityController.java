package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.UserByRepository;

import java.security.Principal;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/community")
public class CommunityController {

    private final CommunityRepository communityRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserByRepository userByRepository;
    private final GameRepository gameRepository;

    @GetMapping("/list/{appid}")
    public String viewCommunity(@PathVariable("appid") String appid, Principal principal, Model model) { // 커뮤니티 게시판
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        Community community = communityRepository.findByGame(game)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다."));

        // 로그인 유저 : 커뮤니티 즐겨찾기 등록 여부
        boolean isFavorite = false;

        if (principal != null) {
            UserBy user = userByRepository.findById(principal.getName())
                    .orElseThrow(() -> new RuntimeException("유저 없음"));

            isFavorite = favoriteRepository.existsByUserAndCommunity(user, community);
        }

        model.addAttribute("community", community);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("game", game);

        return "community/list";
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
