package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.GameService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/genre")
public class MainAPIController {

    private final GameService gameService;

    @GetMapping("/main")
    public ResponseEntity<List<GameDTO>> getGamesByGenre(
            @RequestParam String abc,
            @RequestParam(required = false) List<String> tags) {
        if (tags != null && Objects.equals(tags.get(0), "전체")) {
            return ResponseEntity.ok(gameService.getGameDTOsForPopular());
        }
        List<GameDTO> games = gameService.getGameDTOsByGenre(tags);
        return ResponseEntity.ok(games);
    }

    @GetMapping("/game")
    public ResponseEntity<List<GameDTO>> getGamesByGenreWithRating(
            @RequestParam String abc,
            @RequestParam(required = false) List<String> tags) {

        List<GameDTO> games = gameService.getGameDTOsForGenreWithRatingAll(tags);
        return ResponseEntity.ok(games);
    }
}
