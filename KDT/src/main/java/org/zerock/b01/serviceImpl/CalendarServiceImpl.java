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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements CalendarService {
    private final GameRepository gameRepository;

    @Override
    public Map<LocalDate, List<CalendarDTO>> getGamesByMonth(String month, List<String> tags) {
        List<Game> games = (tags == null || tags.isEmpty())
                ? gameRepository.findByMonth(month)
                : gameRepository.findByMonthAndTags(month, tags);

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
