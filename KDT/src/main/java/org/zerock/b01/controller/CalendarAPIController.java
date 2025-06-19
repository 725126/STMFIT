package org.zerock.b01.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.dto.CalendarDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.CalendarService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarAPIController {

    private final CalendarService calendarService;

    @GetMapping
    public ResponseEntity<Map<LocalDate, List<CalendarDTO>>> getCalendarGames(
            @RequestParam String yearMonth,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) String demoFilter) {
        return ResponseEntity.ok(calendarService.getGamesByYearMonth(yearMonth, tags, demoFilter));
    }
}
