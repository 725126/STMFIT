package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

@Log4j2
@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements CalendarService {
    private static final Logger log = LogManager.getLogger(CalendarServiceImpl.class);
    private final GameRepository gameRepository;

    @Override
    public Map<LocalDate, List<CalendarDTO>> getGamesByYearMonth(
            String yearMonth, List<String> tags, boolean demo, boolean korean) {

        // 1) (장르 필터링한) 모든 게임을 가져오도록
        List<Game> games;

        if (tags == null || tags.isEmpty() || tags.contains("전체")) {
            // 태그 조건 없으면 그냥 월별 조회
            games = gameRepository.findByYearMonth(yearMonth);
        } else {
            // 태그 조건 있으면 GameTag 중간 엔티티를 거쳐 조회
            games = gameRepository.findByYearMonthAndTags(yearMonth, tags)
                    .stream()
                    .distinct()  // Java에서 중복 제거
                    .collect(Collectors.toList());
        }

        Predicate<Game> predicate = g -> true;
        // 2) 데모 보유 여부 필터 : demo 가 true 면 demo==true 인 것만 필터
        if (demo) predicate = predicate.and(Game::isDemo);
        // 3) 한국어 지원 필터 : korean 이 true 면 korean==true 인 것만 필터
        if (korean) predicate = predicate.and(Game::isKoreanSupport);

        List<Game> filteredGames = games.stream()
                .filter(predicate)
                .toList();

        // false 이거나 다른 값이면 그대로 전체 리스트

        // 4) 날짜별로 그룹핑 후 DTO 매핑
        return filteredGames.stream()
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
                                        .build(),
                                Collectors.toList())
                ));
    }
}
