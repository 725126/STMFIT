package org.zerock.b01.controller;


import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

@Log4j2
@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarAPIController {

    private static final Logger log = LogManager.getLogger(CalendarAPIController.class);
    private final CalendarService calendarService;

    @GetMapping
    public ResponseEntity<Map<LocalDate, List<CalendarDTO>>> getCalendarGames(
            @RequestParam String yearMonth,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue="false") boolean demo,
            @RequestParam(defaultValue="false") boolean korean) {

        return ResponseEntity.ok(calendarService.getGamesByYearMonth(yearMonth, tags, demo, korean));
    }
}
