package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.GameRepository;

import java.util.List;
import java.util.Map;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/games")
public class GameAPIController {

    private final GameRepository gameRepository;
    private final CommunityRepository communityRepository;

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

    @GetMapping("/autocompleteSearch")
    public ResponseEntity<List<Map<String, String>>> autocompleteSearch(@RequestParam("query") String query) {
        List<Game> games = gameRepository.searchUnregisteredGames(query, PageRequest.of(0, 50));

        List<Map<String, String>> result = games.stream()
                .map(g -> Map.of(
                        "title", g.getName(),
                        "steamUrl", g.getGameUrl(),
                        "appId", g.getAppid(),
                        "communityCheck", String.valueOf(communityRepository.communityCheck(g.getAppid()))
                ))
                .toList();

        return ResponseEntity.ok(result);
    }
}
