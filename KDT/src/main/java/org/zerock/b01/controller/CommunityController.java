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
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.GameRepository;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/community")
public class CommunityController {

    private final CommunityRepository communityRepository;
    private final GameRepository gameRepository;

    @GetMapping("/list/{appid}")
    public String viewCommunity(@PathVariable("appid") String appid, Model model) {
        Game game = gameRepository.findById(appid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게임입니다: " + appid));

        Community community = communityRepository.findByGame(game)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 존재하지 않습니다."));

        model.addAttribute("community", community);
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
