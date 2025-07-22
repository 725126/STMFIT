package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.GameService;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/games")
public class GameAPIController {

    private final GameRepository gameRepository;
    private final CommunityRepository communityRepository;
    private final FavoriteRepository favoriteRepository;
    private final GameService gameService;

    @GetMapping("/autocomplete")
    public ResponseEntity<List<Map<String, String>>> autocomplete(@RequestParam("query") String query) {
        List<Game> games = gameRepository.searchUnregisteredGames(query, PageRequest.of(0, 10));

        List<Map<String, String>> result = games.stream()
                .map(g -> Map.of(
                        "appid", g.getAppid(),
                        "name", g.getName()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/findGames")
    public ResponseEntity<List<Map<String, String>>> findGames(@RequestParam("query") String query) {
        List<Game> games = gameRepository.searchRegisteredGames(query);

        if (games.isEmpty()) {
            // 빈 리스트 반환 (에러 메시지는 클라이언트에서 처리)
            return ResponseEntity.status(409)
                    .body(List.of(Map.of("error", "찾는 게임이 존재하지 않습니다.")));
        } else {
            List<Map<String, String>> result = games.stream()
                    .map(g -> Map.of(
                            "appid", g.getAppid(),
                            "name", g.getName()
                    ))
                    .toList();

            return ResponseEntity.ok(result);
        }
    }

    @GetMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestParam("url") String url) {
        Pattern pattern = Pattern.compile("store\\.steampowered\\.com/app/(\\d+)");
        Matcher matcher = pattern.matcher(url);
        String appid = null;

        if (!matcher.find()) {
            return ResponseEntity.badRequest().body(Map.of("error", "게임을 찾을 수 없습니다."));
        }

        appid = matcher.group(1);
        Game game = gameRepository.findGameByAppId(appid);

        if (game == null) {
            // 새로 등록
            gameService.updateGameData(appid);
            game = gameRepository.findGameByAppId(appid);
            Map<String, String> result = Map.of(
                    "appid", game.getAppid(),
                    "name", game.getName()
            );
            return ResponseEntity.ok(result);
        } else {
            // 이미 등록됨
            return ResponseEntity.status(409).body(Map.of(
                    "error", "이미 등록된 게임입니다.",
                    "appid", game.getAppid(),
                    "name", game.getName()
            ));
        }
    }

    @GetMapping("/autocompleteSearch")
    public ResponseEntity<List<Map<String, String>>> autocompleteSearch(@RequestParam("query") String query) {
        List<Game> games = gameRepository.searchUnregisteredGames(query, PageRequest.of(0, 50));

        log.info("서버연결원활");

        List<Object[]> favoriteCountData = favoriteRepository.getFavoriteCountsGroupedByCommunity();
        Map<String, String> favoriteCountMap = favoriteCountData.stream()
                .collect(Collectors.toMap(
                        obj -> String.valueOf(obj[0]), // communityId (appId와 동일하다고 가정)
                        obj -> String.valueOf(obj[1]) // 좋아요 수 (Long -> String 변환)
                ));

        // 3. 게임 목록을 Map으로 변환하면서 좋아요 수 추가
        List<Map<String, String>> result = games.stream()
                .map(g -> {
                    String appId = g.getAppid();
                    String communityCheck = String.valueOf(communityRepository.communityCheck(appId));
                    // 해당 appId의 좋아요 수를 favoriteCountMap에서 가져오거나, 없으면 "0"으로 설정
                    String favoriteCount = favoriteCountMap.getOrDefault(appId, "0"); // <--- 이 부분 추가

                    return Map.of(
                            "title", g.getName(),
                            "steamUrl", g.getGameUrl(),
                            "appId", appId,
                            "communityCheck", communityCheck,
                            "favoriteCount", favoriteCount // <--- 이 부분 추가
                    );
                })
                .toList();

        return ResponseEntity.ok(result);
    }
}
