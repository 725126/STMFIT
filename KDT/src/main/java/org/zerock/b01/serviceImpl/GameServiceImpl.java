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
import java.util.HashSet;
import java.util.List;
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
                    Game game = convertToEntity(dto);
                    gameRepository.save(game);
                }

                System.out.println("✔ " + jsonFile.getName() + " → 처리 완료");
            }
        }
    }

    private Game convertToEntity(GameDTO dto) {
        Set<Tag> tagEntities = new HashSet<>();
        if (dto.getTags() != null) {
            for (String tagId : dto.getTags()) {
                // DB에서 기존 태그 찾거나 없으면 새로 생성
                Tag tag = tagRepository.findByName(tagId)
                        .orElseGet(() -> tagRepository.save(new Tag(tagId)));
                tagEntities.add(tag);
            }
        }

        return Game.builder()
                .appid(dto.getAppid())
                .name(dto.getName())
                .thumbnailUrl(dto.getThumbnailUrl())
                .gameUrl(dto.getGameUrl())
                .rating(dto.getRating())
                .reviewScore(dto.getReviewScore())
                .price(dto.getPrice())
                .discount(dto.getDiscount())
                .releaseDate(dto.getReleaseDate())
                .developer(dto.getDeveloper())
                .koreanSupport(dto.isKoreanSupport())
                .tags(tagEntities)
                .build();
    }
}
