package org.zerock.b01.serviceImpl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Tag;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.TagRepository;
import org.zerock.b01.service.GameService;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final TagRepository tagRepository;

    @Value("${org.zerock.upload.json}")
    private String folderPath;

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

        // 개발자 문자열 정제
        String developer = dto.getDeveloper();
        if (developer != null) {
            developer = developer.replace("개발자:", "").trim();
        }

        // 할인율 문자열 정제
        String discount = "0";
        String discountStr = dto.getDiscount();
        if (discountStr != null && !discountStr.equalsIgnoreCase("N/A")) {
            discount = discountStr.replace("%", "").replace("-", "").trim();
        }


        String price = "0";
        if(dto.getPrice() != null && dto.getPrice().equalsIgnoreCase("N/A")){
            price = "0";
        } else {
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
                .thumbnailUrl(dto.getThumbnailUrl())
                .gameUrl(dto.getGameUrl())
                .rating(rating)
                .reviewScore(review_score)
                .price(price)
                .discount(discount) // String 처리
                .releaseDate(releaseDate)
                .developer(developer)
                .koreanSupport(dto.isKoreanSupport())
                .tags(tagEntities)
                .build();

        gameRepository.save(game);
    }
}
