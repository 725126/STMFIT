package org.zerock.b01.serviceImpl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Developer;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Tag;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDetailDTO;
import org.zerock.b01.dto.steamDTO.SteamReviewDTO;
import org.zerock.b01.repository.DeveloperRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.TagRepository;
import org.zerock.b01.service.GameService;
import org.zerock.b01.service.SteamSpyService;

import org.jsoup.Jsoup;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Log4j2
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final TagRepository tagRepository;
    private final DeveloperRepository developerRepository;
    private final SteamSpyService steamSpyService;
    private final ModelMapper modelMapper;


    @Value("${org.zerock.upload.json}")
    private String folderPath;

    public List<GameDTO> getGameDTOsForMonth() {
        LocalDate today = LocalDate.now();
        String startDateStr = today.minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDateStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        List<Game> games = gameRepository.findGamesBetween(startDateStr, endDateStr, "%Demo%");

        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            // releaseDateUse가 이미 LocalDate라면 별도 파싱 필요 없음
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }

        return gameDTOs;
    }

    public List<GameDTO> getGameDTOsForPopular(){

        List<Game> games = gameRepository.findGames("%Demo%");
        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            // releaseDateUse가 이미 LocalDate라면 별도 파싱 필요 없음
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }
        return gameDTOs;
    }

    public List<GameDTO> getGameDTOsByGenre(List<String> genre) {
        List<Game> games = gameRepository.findGamesByGenre(genre);
        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            // releaseDateUse가 이미 LocalDate라면 별도 파싱 필요 없음
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }
        return gameDTOs;
    }


    public void importGamesFromJson() throws Exception {
        ClassLoader classLoader = getClass().getClassLoader();
        URL resource = classLoader.getResource(folderPath);

        if (resource == null) {
            throw new IllegalArgumentException("지정한 JSON 폴더를 찾을 수 없습니다: " + folderPath);
        }

        // 실제 파일 디렉토리 객체 얻기
        File folder = new File(resource.toURI());

        File[] jsonFiles = folder.listFiles((dir, name) -> name.endsWith(".json"));

        if (jsonFiles == null || jsonFiles.length == 0) {
            System.out.println("JSON 파일이 없습니다.");
            return;
        }

        Gson gson = new Gson();

        for (File jsonFile : jsonFiles) {
            try (Reader reader = new FileReader(jsonFile, StandardCharsets.UTF_8)) {
                List<GameDTO> gameDTOList = gson.fromJson(reader, new TypeToken<List<GameDTO>>() {}.getType());

                for (GameDTO dto : gameDTOList) {
                    convertToEntity(dto);
                }

                System.out.println("✔ " + jsonFile.getName() + " → 처리 완료");
            }
            
        }
    }

    private void convertToEntity(GameDTO dto) {
        //이름없는게임, 중복 이름 DB 추가 안함
        if(dto.getName().equalsIgnoreCase("N/A") || gameRepository.existsByName(dto.getName())) {
            return;
        }

        // 개발자 문자열 정제 및 분리
        Set<Developer> developerEntities = new HashSet<>();
        String developerStr = dto.getDeveloper();
        if (developerStr != null) {
            developerStr = developerStr.replace("개발자:", "").trim();
            if (!developerStr.isEmpty()) {
                String[] developersArr = developerStr.split("\\s*,\\s*");  // 쉼표+공백 제거
                for (String devName : developersArr) {
                    if (devName.isEmpty()) continue;
                    Developer dev = developerRepository.findByName(devName)
                            .orElseGet(() -> developerRepository.save(new Developer(devName)));
                    developerEntities.add(dev);
                }
            }
        }

        // 할인율 문자열 정제
        String discount = "0";
        String discountStr = dto.getDiscount();
        if (discountStr != null && !discountStr.equalsIgnoreCase("N/A")) {
            discount = discountStr.replace("%", "").replace("-", "").trim();
        }


        String price = dto.getPrice();
        if(dto.getPrice() != null && dto.getPrice().equalsIgnoreCase("N/A")){
            price = "0";
        } else if(dto.getPrice() != null && !dto.getPrice().equalsIgnoreCase("N/A")) {
            price = price.replace("₩", "").trim();
        }

        String rating = dto.getRating();
        if(dto.getRating() != null && dto.getRating().equalsIgnoreCase("N/A")){
            rating = "사용자 평가 없음";
        }

        String review_score = dto.getReviewScore();
        if(dto.getReviewScore() != null && dto.getReviewScore().equalsIgnoreCase("N/A")){
            review_score = "0";
        }

        String releaseDate = dto.getReleaseDate();
        if(dto.getReleaseDate() != null && dto.getReleaseDate().equalsIgnoreCase("출시 예정")){
            releaseDate = "미정";
        } else if (releaseDate != null) {
            try {
                // 날짜 패턴에 따라 분기
                if (releaseDate.matches("\\d{4}년 \\d{1,2}월 \\d{1,2}일")) {
                    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일");
                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                    LocalDate date = LocalDate.parse(releaseDate, inputFormatter);
                    releaseDate = date.format(outputFormatter);
                } else {
                    // "2025년" 또는 "2025년 6월" 등: 처리하지 않음
                    releaseDate = releaseDate + " 출시";
                }
            } catch (Exception e) {
                // 예외 발생 시도 안전하게 "미정" 처리
                releaseDate = "미정";
            }
        }

        // 태그 매핑
        Set<Tag> tagEntities = new HashSet<>();
        if (dto.getTags() != null) {
            for (String tagName : dto.getTags()) {
                Tag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(new Tag(tagName)));
                tagEntities.add(tag);
            }
        }

        Game game = Game.builder()
                .appid(dto.getAppid())
                .name(dto.getName())
                .demo(dto.getDemo())
                .thumbnailUrl(dto.getThumbnailUrl())
                .gameUrl(dto.getGameUrl())
                .rating(rating)
                .reviewScore(review_score)
                .price(price)
                .discount(discount) // String 처리
                .releaseDate(releaseDate)
                .developers(developerEntities)
                .koreanSupport(dto.isKoreanSupport())
                .tags(tagEntities)
                .build();

        gameRepository.save(game);
    }

    public void updateGameData(String appid) {
        SteamGameDetailDTO dto = steamSpyService.getGameDetailStore(appid);

        // 썸네일
        String thumbnailUrl = dto.getHeader_image();

        // 게임 URL (예시 구성 - URL 패턴 맞춰 조합)
        String gameUrl = "https://store.steampowered.com/app/" + dto.getAppid();

        // 할인율 문자열 정제
        String discount = "0";
        Integer discountPercent = dto.getPrice_overview() != null ? dto.getPrice_overview().getDiscount_percent() : null;
        String discountStr = discountPercent != null ? String.valueOf(discountPercent) : "0";  // 기본값 설정
        if (!discountStr.equalsIgnoreCase("N/A")) {
            discount = discountStr.replace("%", "").replace("-", "").trim();
        }


        String price = "0";  // 기본값 설정
        if (dto.getPrice_overview() != null) {
            int finalPrice = dto.getPrice_overview().getFinalPrice() / 100;
            price = NumberFormat.getNumberInstance(Locale.US).format(finalPrice);
        }
        price = price.replace("₩", "").trim();

        String rating = getReviewSummaryByCrawling(appid).getQuerySummary().getReviewScoreDesc();
        if(rating.equalsIgnoreCase("N/A")){
            rating = "사용자 평가 없음";
        } else {
            switch (rating) {
                case "Very Positive":
                    rating = "매우 긍정적";
                    break;
                case "Positive":
                    rating = "긍정적";
                    break;
                case "Mixed":
                    rating = "복합적";
                    break;
                case "Negative":
                    rating = "부정적";
                    break;
                case "Very Negative":
                    rating = "매우 부정적";
                    break;
                default:
                    rating = rating; // 알 수 없는 값은 그대로 표시
                    break;
            }
        }

        String review_score = getReviewSummaryByCrawling(appid).getQuerySummary().getReviewScore();
        if(review_score != null && review_score.equalsIgnoreCase("N/A")){
            review_score = "0";
        }

        String review_count = getReviewSummaryByCrawling(appid).getQuerySummary().getReviewCount();
        if(review_count != null && review_count.equalsIgnoreCase("N/A")){
            review_count = "0";
        }

        // 출시일
        String releaseDate = "미정";
        if (dto.getRelease_date() != null && dto.getRelease_date().getDate() != null) {
            String rawDate = dto.getRelease_date().getDate().trim();
            try {
                if (rawDate.matches("\\d{4}년\\s?\\d{1,2}월\\s?\\d{1,2}일")) {
                    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일");
                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    releaseDate = LocalDate.parse(rawDate, inputFormatter).format(outputFormatter);
                } else if (rawDate.matches("\\d{4}년")) {
                    releaseDate = rawDate.replace("년", "").trim() + " 출시";
                } else {
                    releaseDate = rawDate;
                }
            } catch (Exception e) {
                releaseDate = "미정";
            }
        }

        // 개발자 문자열 정제 및 엔티티 변환
        Set<Developer> developerEntities = new HashSet<>();
        if (dto.getDevelopers() != null && !dto.getDevelopers().isEmpty()) {
            for (String devName : dto.getDevelopers()) {
                if (devName == null || devName.trim().isEmpty()) continue;
                String trimmedDevName = devName.trim();

                if (trimmedDevName.length() > 255) {
                    trimmedDevName = trimmedDevName.substring(0, 255);
                }

                final String finalDevName = trimmedDevName;  // 여기!

                Developer dev = developerRepository.findByName(finalDevName)
                        .orElseGet(() -> developerRepository.save(new Developer(finalDevName)));

                developerEntities.add(dev);
            }
        }

        // 태그 (카테고리, 장르 통합 예시)
        Set<Tag> tagEntities = new HashSet<>();
        if (dto.getCategories() != null) {
            for (SteamGameDetailDTO.Category category : dto.getCategories()) {
                Tag tag = tagRepository.findByName(category.getDescription())
                        .orElseGet(() -> tagRepository.save(new Tag(category.getDescription())));
                tagEntities.add(tag);
            }
        }
        if (dto.getGenres() != null) {
            for (SteamGameDetailDTO.Genre genre : dto.getGenres()) {
                Tag tag = tagRepository.findByName(genre.getDescription())
                        .orElseGet(() -> tagRepository.save(new Tag(genre.getDescription())));
                tagEntities.add(tag);
            }
        }

        // 새 Game 객체 생성
        Game game = Game.builder()
                .appid(String.valueOf(dto.getAppid()))
                .name(dto.getName())
                .thumbnailUrl(thumbnailUrl)
                .gameUrl(gameUrl)
                .rating(rating)
                .reviewScore(review_score)
                .reviewCount(review_count)
                .price(price)
                .discount(discount)
                .releaseDate(releaseDate)
                .developers(developerEntities)
                .koreanSupport(dto.getSupported_languages() != null && dto.getSupported_languages().contains("Korean"))
                .tags(tagEntities)
                .build();

        gameRepository.save(game);
    }

    public SteamReviewDTO getReviewSummaryByCrawling(String appid) {
        String url = "https://store.steampowered.com/app/" + appid + "?l=koreana"; // 한글 페이지 크롤링

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .get();

            Element reviewSummaryElRating = doc.selectFirst(".user_reviews .game_review_summary");
            Element reviewSummaryElScore = doc.selectFirst("meta[itemprop=ratingValue]");
            Element reviewSummaryElCount = doc.selectFirst("meta[itemprop=reviewCount]");
            log.info("리뷰카운트EL {}", reviewSummaryElCount);

            if (reviewSummaryElRating != null) {
                String reviewText = reviewSummaryElRating.text(); // 예: "압도적으로 긍정적"
                String reviewScore = reviewSummaryElScore.attr("content");
                String reviewCount = reviewSummaryElCount.attr("content");
                log.info("리뷰카운트 {}", reviewCount);

                // DTO 구성
                SteamReviewDTO reviewDTO = new SteamReviewDTO();
                SteamReviewDTO.QuerySummary querySummary = new SteamReviewDTO.QuerySummary();
                querySummary.setReviewScoreDesc(reviewText); // 사용자 평가 텍스트
                querySummary.setReviewScore(reviewScore); // 점수는 별도로 계산하거나 0으로 초기화
                querySummary.setReviewCount(reviewCount);
                reviewDTO.setQuerySummary(querySummary);

                return reviewDTO;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // 실패 시 null 반환
    }
}
