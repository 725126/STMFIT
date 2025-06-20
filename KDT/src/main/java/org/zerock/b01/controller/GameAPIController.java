package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.domain.Game;
import org.zerock.b01.repository.GameRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/games")
public class GameAPIController {

    private final GameRepository gameRepository;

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
}
