package org.zerock.b01.controller;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.service.GameService;
import org.zerock.b01.service.PageService;

import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;
    private final PageService pageService;

    @GetMapping("/list")
    public void getListGames(Model model) {
        List<GameDTO> gameDTOs = gameService.getGameDTOsForPopular();
        model.addAttribute("gameDTOs", gameDTOs);
    }

    @GetMapping("/list/data")
    @ResponseBody
    public PageResponseDTO<GameDTO> getPagedGames(PageRequestDTO pageRequestDTO) {
        PageResponseDTO<GameDTO> test = pageService.gameListWithAll(pageRequestDTO);
        return pageService.gameListWithAll(pageRequestDTO);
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
