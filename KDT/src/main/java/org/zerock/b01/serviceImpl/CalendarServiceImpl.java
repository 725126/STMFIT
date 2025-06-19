package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.CalendarDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.CalendarService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements CalendarService {
    private final GameRepository gameRepository;

    @Override
    public Map<LocalDate, List<CalendarDTO>> getGamesByYearMonth(String yearMonth, List<String> tags, String demoFilter) {
        List<Game> games = (tags == null || tags.isEmpty())
                ? gameRepository.findByYearMonth(yearMonth)
                : gameRepository.findByYearMonthAndTags(yearMonth, tags);

        Predicate<Game> isDemo = g ->
                g.getName().contains("데모") ||
                        g.getName().toLowerCase().contains("demo") ||
                        g.getName().toLowerCase().contains("체험판") ||
                        g.getName().toLowerCase().contains("prologue");

        if ("only".equalsIgnoreCase(demoFilter)) {
            games = games.stream().filter(isDemo).toList();
        } else if ("exclude".equalsIgnoreCase(demoFilter)) {
            games = games.stream().filter(isDemo.negate()).toList();
        }

        return games.stream()
                .collect(Collectors.groupingBy(
                        g -> LocalDate.parse(g.getReleaseDate()),
                        TreeMap::new,
                        Collectors.mapping(g -> CalendarDTO.builder()
                                .appid(g.getAppid())
                                .name(g.getName())
                                .thumbnailUrl(g.getThumbnailUrl())
                                .gameUrl(g.getGameUrl())
                                .releaseDate(g.getReleaseDate())
                                .price(g.getPrice())
                                .discount(g.getDiscount())
                                .build(), Collectors.toList())
                ));

    }
}
