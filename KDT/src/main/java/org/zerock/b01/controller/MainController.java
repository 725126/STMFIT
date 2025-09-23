package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.service.GameService;
import org.zerock.b01.service.SteamService;
import org.zerock.b01.service.SteamSpyService;
import org.zerock.b01.service.UserByService;

import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping
public class MainController {
    private final SteamSpyService steamSpyService;
    private final GameService gameService;

//    @GetMapping
//    public String mainPage(Model model) {
//        List<GameDTO> gameDTOResents = gameService.getGameDTOsForMonth();
//        List<GameDTO> gameDTOs = gameService.getGameDTOsForPopular();
//        List<GameDTO> top100s = gameService.getGameListTop100(steamSpyService.viewTop100In2Weeks());
//        List<Community> favorites = gameService.findGameDTOs();
//
//        log.info("인기작 확인 top100 {}", top100s); //게임이 없어서 찾기가 안됨
//
//        model.addAttribute("favorites", favorites);
//        model.addAttribute("gameDTOResents", gameDTOResents);
//        model.addAttribute("gameDTOs", gameDTOs);
//
//        return "homePage/main";
//    }
}
