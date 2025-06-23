package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.service.GameService;

import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;

    @GetMapping("/list")
    public void list(Model model) {
        List<GameDTO> gameDTOs = gameService.getGameDTOsForPopular();
        model.addAttribute("gameDTOs", gameDTOs);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/create")
    public String create(@RequestParam(required = false) String appid,
                       @RequestParam(required = false) String name,
                       Model model) {
        log.info("create");

        model.addAttribute("appid", appid);
        model.addAttribute("name", name);

        return "game/create";
    }
}
