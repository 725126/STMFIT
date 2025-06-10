package org.zerock.b01.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDetailDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Log4j2
@Controller
@RequiredArgsConstructor
public class SteamController {

    private WebClient webClient = WebClient.create();
    private static final String BASE_URL = "https://steamspy.com/api.php?request=";

    // ✅ 1. 최근 2주간 Top 100 게임
    @GetMapping("/steam/top100in2weeks")
    public String viewTop100In2Weeks(Model model,
                                     @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                     HttpServletRequest request) {

        String json = fetchSteamSpyData("top100in2weeks"); // JSON만 가져오는 메서드
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

        model.addAttribute("top100in2weeks", gameList);
        log.info("game " + gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }

        return returnUrl; // Thymeleaf 등으로 렌더링될 HTML 이름
    }

    // ✅ 2. 역대 플레이 기준 Top 100
    @GetMapping("/steam/top100forever")
    public String getTop100Forever(Model model,
                                   @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                   HttpServletRequest request) {
        String json = fetchSteamSpyData("top100forever");
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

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
        String json = fetchSteamSpyData("top100owned");
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

        model.addAttribute("top100owned", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 4. 특정 앱 상세 정보
    @GetMapping("/steam/appdetails")
    public String getAppDetails(@RequestParam("appid") String appid, Model model,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {
        String json = fetchSteamSpyData("appdetails&appid=" + appid);
        SteamGameDTO game = parseSingleGameFromJson(json);

        model.addAttribute("appdetails", game);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 5. 특정 장르 게임 목록
    @GetMapping("/steam/genre")
    public String getGamesByGenre(@RequestParam("genre") String genre, Model model,
                                  @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                  HttpServletRequest request) {
        String json = fetchSteamSpyData("genre&genre=" + genre.replace(" ", "+"));
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

        model.addAttribute("genre", gameList);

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
        String json = fetchSteamSpyData("tag&tag=" + tag.replace(" ", "+"));
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

        model.addAttribute("tag", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    // ✅ 7. 전체 게임 목록 (페이지 기반, 1페이지당 1000개)
    @GetMapping("/steam/all")
    public String getAllGames(@RequestParam(name = "page", defaultValue = "0") int page, Model model,
                              @RequestParam(value = "returnUrl", required = false) String returnUrl,
                              HttpServletRequest request) {
        String json = fetchSteamSpyData("all&page=" + page);
        List<SteamGameDTO> gameList = parseGameListFromJson(json);

        model.addAttribute("page", gameList);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();  // 현재 요청 URI를 뷰 이름으로 사용
        }
        return returnUrl;
    }

    @GetMapping("/steam/detail/game")
    public String getGameDetail(@RequestParam("gameid") String gameid, Model model,
                                @RequestParam(value = "returnUrl", required = false) String returnUrl,
                                HttpServletRequest request) {

        String url = "https://store.steampowered.com/api/appdetails?appids=" + gameid + "&cc=KR";

        String json = null;
        try {
            log.info("Requesting Steam Store API: {}", url);
            json = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // block()으로 동기 호출로 만듦
        } catch (Exception e) {
            log.error("Steam Store API error: {}", e.getMessage());
            json = "{}";
        }

        SteamGameDetailDTO gameDetail = null;
        try {
            ObjectMapper mapper = new ObjectMapper();

            // 명확하게 Map 타입을 명시
            Map<String, AppDetailsWrapper> map = mapper.readValue(json, new TypeReference<Map<String, AppDetailsWrapper>>() {});

            AppDetailsWrapper wrapper = map.get(gameid);
            if (wrapper != null && wrapper.isSuccess()) {
                gameDetail = wrapper.getData();
            } else {
                log.warn("API 호출 성공했으나 게임 데이터 없음 or 실패: appid={}", gameid);
            }
        } catch (Exception e) {
            log.error("Steam Store API 상세 JSON 파싱 오류: {}", e.getMessage());
        }

        log.info("게임디테일 " + gameDetail);
        model.addAttribute("gameDetail", gameDetail);

        if (returnUrl == null || returnUrl.isEmpty()) {
            returnUrl = request.getRequestURI();
        }

        return returnUrl;
    }

    @Data
    public static class AppDetailsWrapper {
        private boolean success;
        private SteamGameDetailDTO data;
    }

    private String fetchSteamSpyData(String query) {
        String url = BASE_URL + query;

        try {
            log.info("Requesting SteamSpy API: {}", url);

            // WebClient로 GET 요청하고 응답을 String으로 받음 (block()으로 동기처리)
            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // 결과가 올 때까지 기다림
        } catch (Exception e) {
            log.error("SteamSpy API error: {}", e.getMessage());
            return "{}"; // 빈 JSON으로 fallback
        }
    }

    private List<SteamGameDTO> parseGameListFromJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // JSON 전체를 Map<String, SteamGameDTO> 형태로 파싱
            Map<String, SteamGameDTO> gameMap = mapper.readValue(
                    json,
                    new TypeReference<>() {}
            );

            return new ArrayList<>(gameMap.values()); // 값만 리스트로 추출
        } catch (Exception e) {
            log.error("JSON 파싱 오류: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private SteamGameDTO parseSingleGameFromJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, SteamGameDTO.class);
        } catch (Exception e) {
            log.error("JSON 단일 게임 파싱 오류: {}", e.getMessage());
            return null;
        }
    }
}