package org.zerock.b01.serviceImpl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;
import org.zerock.b01.repository.DeveloperRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.TagRepository;
import org.zerock.b01.service.GameService;

import org.jsoup.Jsoup;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final TagRepository tagRepository;
    private final DeveloperRepository developerRepository;
    private final ModelMapper modelMapper;
    private final FavoriteRepository favoriteRepository;


    @Value("${org.zerock.upload.json}")
    private String folderPath;

    @Override
    public List<GameDTO> getGameDTOsForMonth() {
        LocalDate today = LocalDate.now();
        String startDate = today.minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        List<Game> games = gameRepository.findGamesBetween(startDate, endDate);
        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            // releaseDateUse가 이미 LocalDate라면 별도 파싱 필요 없음
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }

        return gameDTOs;
    }

    @Override
    public List<GameDTO> getGameDTOsForGenreWithRatingAll(List<String> tag) {

        List<GameDTO> gameDTOs = new ArrayList<>();
        List<Game> games;

        if (tag == null || tag.isEmpty() || "전체".equals(tag.get(0))) {
            games = gameRepository.findGamesByGenreWithRatingAll(null)
                    .stream()
                    .distinct()  // Java 레벨에서 중복 제거
                    .collect(Collectors.toList());
        } else {
            games = gameRepository.findGamesByGenreWithRatingAll(tag)
                    .stream()
                    .distinct()  // Java 레벨에서 중복 제거
                    .collect(Collectors.toList());
        }


        for (Game game : games) {
            // releaseDateUse가 이미 LocalDate라면 별도 파싱 필요 없음
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }
        return gameDTOs;
    }

    @Override
    public List<GameDTO> getGameDTOsForPopular() {

        List<Game> games = gameRepository.findGamesByRating("%Demo%");
        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }
        return gameDTOs;
    }

    @Override
    public List<GameDTO> getGameListTop100(List<SteamGameDTO> appIds) {

        List<GameDTO> gameDTOs = new ArrayList<>();
        for (SteamGameDTO steamGame : appIds) {
            Game game = gameRepository.findGameByAppId(String.valueOf(steamGame.getAppid()));
            if (game == null) {
                return null;
            }
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }

        return gameDTOs;
    }

    @Override
    public List<GameDTO> getGameDTOsByGenre(List<String> genre) {
        List<Game> games = gameRepository.findGamesByGenreWithRating(genre)
                .stream()
                .distinct()  // Java 레벨에서 중복 제거
                .collect(Collectors.toList());

        List<GameDTO> gameDTOs = new ArrayList<>();

        for (Game game : games) {
            GameDTO gameDTO = modelMapper.map(game, GameDTO.class);
            gameDTOs.add(gameDTO);
        }
        return gameDTOs;
    }

    @Override
    public void importGamesFromJson() throws Exception {

        //로컬 디렉토리 접근
//        ClassLoader classLoader = getClass().getClassLoader();
//        File folder = new File(classLoader.getResource(folderPath).getFile());


        // 외부 디렉토리 접근
        File folder = new File(folderPath); // 아마존 folderPath = /home/ubuntu/upload/json/

        if (!folder.exists() || !folder.isDirectory()) {
            throw new IllegalArgumentException("지정한 JSON 폴더를 찾을 수 없습니다: " + folderPath);
        }

        // .json 파일만 필터링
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
        if (dto.getName().equalsIgnoreCase("N/A") || gameRepository.existsByName(dto.getName())) {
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
        if (dto.getPrice() != null && dto.getPrice().equalsIgnoreCase("N/A")) {
            price = "0";
        } else if (dto.getPrice() != null && !dto.getPrice().equalsIgnoreCase("N/A")) {
            price = price.replace("₩", "").trim();
        }

        String originalPrice = dto.getOriginalPrice();
        if (dto.getOriginalPrice() != null && dto.getOriginalPrice().equalsIgnoreCase("N/A")) {
            originalPrice = "0";
        } else if (dto.getOriginalPrice() != null && !dto.getOriginalPrice().equalsIgnoreCase("N/A")) {
            originalPrice = originalPrice.replace("₩", "").trim();
        }

        String reviewCount = dto.getReviewCount();
        if (dto.getReviewCount() != null && dto.getReviewCount().equalsIgnoreCase("N/A")) {
            reviewCount = "0";
        }

        String rating = dto.getRating();
        if (dto.getRating() != null && dto.getRating().equalsIgnoreCase("N/A")) {
            rating = "사용자 평가 없음";
        }

        String review_score = dto.getReviewScore();
        if (dto.getReviewScore() != null && dto.getReviewScore().equalsIgnoreCase("N/A")) {
            review_score = "0";
        }

        String releaseDate = dto.getReleaseDate();
        if (dto.getReleaseDate() != null && dto.getReleaseDate().equalsIgnoreCase("출시 예정")) {
            releaseDate = "미정";
        } else if (releaseDate != null) {
            try {
                // 날짜 패턴에 따라 분기
                if (releaseDate.matches("\\d{4}년 \\d{1,2}월 \\d{1,2}일")) {
                    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일");
                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                    LocalDate date = LocalDate.parse(releaseDate, inputFormatter);
                    releaseDate = date.format(outputFormatter);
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
                .originalPrice(originalPrice)
                .reviewScore(review_score)
                .reviewCount(reviewCount)
                .price(price)
                .discount(discount)
                .releaseDate(releaseDate)
                .koreanSupport(dto.isKoreanSupport())
                .build();

// Developer 매핑
        for (Developer developer : developerEntities) {
            GameDeveloper gd = GameDeveloper.builder()
                    .game(game)
                    .developer(developer)
                    .build();
            game.getDevelopers().add(gd);
        }

// Tag 매핑
        for (Tag tag : tagEntities) {
            GameTag gt = GameTag.builder()
                    .game(game)
                    .tag(tag)
                    .build();
            game.getTags().add(gt);
        }

        gameRepository.save(game);
    }

    @Override
    public void updateGameData(String appid, boolean auto) {
        if (!auto) {
            gameRepository.save(buildGame(appid));
        } else {
            List<String> appIds;
            List<Game> games = new ArrayList<>();
            appIds = gameRepository.findAllAppIds();
            for (String autoId : appIds) {
                Game game = buildGame(autoId); // updateGameData에서 entity 만드는 부분만
                games.add(game);
            }
            gameRepository.saveAll(games);
        }
    }

    //크롤링 기반 데이터 가져오기
    public GameDTO getGameDTOFromSteam(String appid) {
        String url = "https://store.steampowered.com/app/" + appid + "/?l=koreana";

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .get();

            // 게임 이름
            Element nameTag = doc.selectFirst(".apphub_AppName");
            String name = nameTag != null ? nameTag.text().trim() : "N/A";

            if (isExcludedGame(name)) {
                log.info("제외된 게임: {}", name);
                return null;
            }

            // 데모 여부
            String demo = checkDemoAvailable(doc);  // "Y" or "N"

            // 태그
            Elements tagElements = doc.select("a.app_tag");
            Set<String> tags = tagElements.stream()
                    .map(el -> el.text().trim())
                    .filter(tag -> !tag.isEmpty())
                    .collect(Collectors.toSet());

            // 썸네일
            Element thumbnailTag = doc.selectFirst("img.game_header_image_full");
            String thumbnailUrl = thumbnailTag != null ? thumbnailTag.attr("src") : "N/A";

            // 평점
            Element ratingTag = doc.selectFirst("span.title_reviews");
            if (ratingTag == null) {
                ratingTag = doc.selectFirst("span.game_review_summary");
            }
            String rating = ratingTag != null ? ratingTag.text().trim() : "N/A";

            // 점수
            Element scoreTag = doc.selectFirst("meta[itemprop=ratingValue]");
            String reviewScore = scoreTag != null ? scoreTag.attr("content") : "N/A";

            // 리뷰 수
            Element reviewCountTag = doc.selectFirst("meta[itemprop=reviewCount]");
            String reviewCount = reviewCountTag != null ? reviewCountTag.attr("content") : "0";

            // 가격
            Element priceTag = doc.selectFirst("div.discount_final_price");
            Element originalPriceTag;
            if (doc.selectFirst("div.discount_original_price") == null) {
                originalPriceTag = doc.selectFirst("div.game_purchase_price");
            } else {
                originalPriceTag = doc.selectFirst("div.discount_original_price");
            }
            Element discountTag = doc.selectFirst("div.discount_pct");

            String price = priceTag != null ? priceTag.text().trim() : null;
            String originalPrice = originalPriceTag != null ? originalPriceTag.text().trim() : null;
            String discount = discountTag != null ? discountTag.text().trim() : "0";

            // 출시일
            Element releaseTag = doc.selectFirst("div.date");
            String releaseDate = releaseTag != null ? releaseTag.text().trim() : "N/A";

            // 개발사
            Element developerTag = doc.selectFirst("div.dev_row");
            String developer = developerTag != null
                    ? developerTag.text().replace("Developer:", "").replace("개발자:", "").trim()
                    : "N/A";

            // 한글 지원 여부
            boolean koreanSupport = checkKoreanSupport(doc);
            // 최종 DTO 생성
            GameDTO gameDTO = GameDTO.builder()
                    .appid(appid)
                    .name(name)
                    .demo(demo)
                    .tags(tags)
                    .gameUrl(url)
                    .thumbnailUrl(thumbnailUrl)
                    .rating(rating)
                    .reviewScore(reviewScore)
                    .reviewCount(reviewCount)
                    .originalPrice(originalPrice)
                    .price(price)
                    .discount(discount)
                    .releaseDate(releaseDate)
                    .developer(developer)
                    .koreanSupport(koreanSupport)
                    .build();

            return gameDTO;

        } catch (IOException e) {
            log.error("Steam 크롤링 실패 (appid: {})", appid, e);
            return null;
        }
    }

    /**
     * 특정 키워드 기반으로 제외 필터링
     */
    private boolean isExcludedGame(String name) {
        if (name == null) return true;

        String lower = name.toLowerCase();
        return lower.contains("soundtrack") || lower.contains("demo") || lower.contains("dlc");
    }

    /**
     * 데모 여부 확인: "체험판 다운로드" 버튼이 있는지 검사
     */
    private String checkDemoAvailable(Document doc) {
        Element demoButton = doc.selectFirst("div.demo_above_purchase");
        return (demoButton != null) ? "Y" : "N";
    }

    /**
     * 한글 지원 여부 확인: 언어 테이블에서 "한국어" 항목이 있는지 검사
     */
    private boolean checkKoreanSupport(Document doc) {
        Elements langRows = doc.select("table.game_language_options tr");
        //log.info("데이터확인 {}", langRows);
        for (Element row : langRows) {
            Element langCell = row.selectFirst("td");
            if (langCell == null) continue; // null 방어

            String lang = langCell.text();
            if (lang.contains("한국어") || lang.contains("Korean")) {
                Elements support = row.select("td");
                for (int i = 1; i < support.size(); i++) {
                    String text = support.get(i).text();
                    if (text.contains("✔") || text.contains("✓")) { // 둘 다 체크
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public List<Community> findGameDTOs() {
        List<Community> communities = favoriteRepository.findTopPopularCommunity();
        return communities.stream()
                .limit(12)
                .collect(Collectors.toList());
    }

    public Game buildGame(String appid){
        GameDTO dto = getGameDTOFromSteam(appid);

        // 썸네일
        String thumbnailUrl = dto.getThumbnailUrl();

        // 할인율 문자열 정제
        String discount = "0";
        String discountStr = dto.getDiscount();
        if (!discountStr.equalsIgnoreCase("N/A")) {
            discount = discountStr.replace("%", "").replace("-", "").trim();
        }

        String demo = "false";
        if (dto.getDemo() != null && dto.getDemo().equalsIgnoreCase("Y")) {
            demo = "true";
        } else {
            demo = "false";
        }

        String price = "0";  // 기본값 설정
        if (dto.getPrice() != null) {
            price = dto.getPrice().replace("₩", "").trim();
        }

        String originalPrice = "0";  // 기본값 설정
        if (dto.getOriginalPrice() != null) {
            originalPrice = dto.getOriginalPrice().replace("₩", "").trim();
        }

        if (price.equals("0") && !originalPrice.equals("0")) {
            price = originalPrice;
        }

        String rating = dto.getRating();
        if (rating.equalsIgnoreCase("N/A")) {
            rating = "사용자 평가 없음";
        } else {
            switch (rating) {
                case "Overwhelmingly Positive":
                    rating = "압도적으로 긍정적";
                    break;
                case "Very Positive":
                    rating = "매우 긍정적";
                    break;
                case "Positive":
                    rating = "긍정적";
                    break;
                case "Mixed":
                    rating = "복합적";
                    break;
                case "Mostly Negative":
                    rating = "대체로 부정적";
                    break;
                case "Negative":
                    rating = "부정적";
                    break;
                case "Very Negative":
                    rating = "매우 부정적";
                    break;
                case "Overwhelmingly Negative":
                    rating = "압도적으로 부정적";
                    break;
                default:
                    rating = rating; // 알 수 없는 값은 그대로 표시
                    break;
            }
        }

        String review_score = dto.getReviewScore();
        if (review_score != null && review_score.equalsIgnoreCase("N/A")) {
            review_score = "0";
        }

        String review_count = dto.getReviewCount();
        if (review_count != null && review_count.equalsIgnoreCase("N/A")) {
            review_count = "0";
        }

        // 출시일
        String releaseDate = "미정";
        if (dto.getReleaseDate() != null) {
            String rawDate = dto.getReleaseDate().trim();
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

        // 태그 (카테고리, 장르 통합 예시)
        Set<Tag> tagEntities = new HashSet<>();
        if (dto.getTags() != null) {
            for (String gameTag : dto.getTags()) {
                Tag tag = tagRepository.findByName(gameTag)
                        .orElseGet(() -> tagRepository.save(new Tag(gameTag)));
                tagEntities.add(tag);
            }
        }

// 새 Game 객체 생성
        Game game = Game.builder()
                .appid(String.valueOf(dto.getAppid()))
                .name(dto.getName())
                .demo(demo)
                .thumbnailUrl(thumbnailUrl)
                .gameUrl(dto.getGameUrl())
                .rating(rating)
                .reviewScore(review_score)
                .reviewCount(review_count)
                .originalPrice(originalPrice)
                .price(price)
                .discount(discount)
                .releaseDate(releaseDate)
                .koreanSupport(dto.isKoreanSupport())
                .build();

// Developer 매핑
        for (Developer developer : developerEntities) {
            GameDeveloper gd = GameDeveloper.builder()
                    .game(game)
                    .developer(developer)
                    .build();
            game.getDevelopers().add(gd);
        }

// Tag 매핑
        for (Tag tag : tagEntities) {
            GameTag gt = GameTag.builder()
                    .game(game)
                    .tag(tag)
                    .build();
            game.getTags().add(gt);
        }

        return game;
    }
}
