package org.zerock.b01.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDetailDTO;
import org.zerock.b01.service.GameService;
import org.zerock.b01.service.SteamSpyService;

import java.util.*;

@Log4j2
@Controller
@RequiredArgsConstructor
public class SteamController {

    private final SteamSpyService steamSpyService;
    private final GameService gameService;

    // ✅ 1. 최근 2주간 Top 100 게임
    @GetMapping("/steam/top100in2weeks")
    public String viewTop100In2Weeks(Model model,
                                     @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                     HttpServletRequest request) {

        List<SteamGameDTO> gameList = steamSpyService.viewTop100In2Weeks();
        model.addAttribute("top100in2weeks", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }

        log.info("게임리스트2주탑100: " + gameList);
        return returnUrl; // Thymeleaf 등으로 렌더링될 HTML 이름
    }

    // ✅ 2. 역대 플레이 기준 Top 100
    @GetMapping("/steam/top100forever")
    public String getTop100Forever(Model model,
                                   @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                   HttpServletRequest request) {

        List<SteamGameDTO> gameList = steamSpyService.getTop100Forever();
        model.addAttribute("top100forever", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 3. 보유자 수 기준 Top 100
    @GetMapping("/steam/top100owned")
    public String getTop100Owned(Model model,
                                 @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                 HttpServletRequest request) {
        List<SteamGameDTO> gameList = steamSpyService.getTop100Owned();

        model.addAttribute("top100owned", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 6. 특정 태그 게임 목록
    @GetMapping("/steam/tag")
    public String getGamesByTag(@RequestParam("tag") String tag, Model model,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {
        List<SteamGameDTO> gameList = steamSpyService.getGamesByTag(tag);

        model.addAttribute("gameList", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 7. 게임 디테일
    @GetMapping("/steam/appdetails")
    public String getGameDetail(@RequestParam("appid") String appid, Model model,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {

        SteamGameDTO gameList = steamSpyService.getGameDetail(appid);
        log.info("테스트입니다 " + gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    @GetMapping("/steam/detail/game/store")
    public String getGameDetailStore(@RequestParam("gameid") String gameid, Model model,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {

        SteamGameDetailDTO gameDetail = steamSpyService.getGameDetailStore(gameid);
        model.addAttribute("gameDetail", gameDetail);

        log.info("게임디테일 " + gameDetail);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();
        }

        return returnUrl;
    }

    @GetMapping("/steam/update/game")
    public String getUpdateGame(@RequestParam("gameid") String gameid,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {

        gameService.updateGameData(gameid, false);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();
        }

        return "redirect:" + returnUrl;
    }

    @GetMapping("/steam/autoUpdate")
    public String autoUpdate(@RequestParam(value = "returnUrl", required = false) String returnUrl,
                             HttpServletRequest request) {

        gameService.updateGameData(null, true);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();
        }

        return "redirect:" + returnUrl;
    }

    @GetMapping("/pathFile/downLoad")
    public String pathFileDownLoad(@RequestParam(value = "returnUrl", required = false) String returnUrl,
                                   HttpServletRequest request) throws Exception {

        gameService.importGamesFromJson();
        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();
        }

        return returnUrl;
    }
}