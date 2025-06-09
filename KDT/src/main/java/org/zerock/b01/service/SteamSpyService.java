package org.zerock.b01.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.zerock.b01.domain.Tag;
import org.zerock.b01.repository.TagRepository;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Log4j2
@Service
public class SteamSpyService {

    private final TagRepository tagRepository;

    public SteamSpyService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // SteamSpy API에서 태그별 인기 게임 리스트 가져오기
    public static String getGamesByTag(String tag) {
        String urlStr = "http://steamspy.com/api.php?request=tag&tag=" + tag;

        try {
            URL url = new URL(urlStr);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("GET");
            con.setConnectTimeout(5000);
            con.setReadTimeout(5000);

            int status = con.getResponseCode();

            BufferedReader in;
            if (status > 299) {
                in = new BufferedReader(new InputStreamReader(con.getErrorStream()));
            } else {
                in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            }

            String inputLine;
            StringBuilder content = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            in.close();
            con.disconnect();

            return content.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void parseAndPrintGames(String json) {
        Gson gson = new Gson();

        // JSON이 appid를 키로 갖는 객체 형태라 Map<String, Object>로 파싱
        Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
        Map<String, Map<String, Object>> gameMap = gson.fromJson(json, type);

        for (String appid : gameMap.keySet()) {
            Map<String, Object> gameInfo = gameMap.get(appid);

            System.out.println("appid: " + appid);
            System.out.println("이름: " + gameInfo.get("name"));
            System.out.println("소유자 수: " + gameInfo.get("owners"));
            System.out.println("가격: " + gameInfo.get("price"));
            System.out.println("-----------------------------");
        }
    }

    @PostConstruct
    public void tagData(){
        if(tagRepository.count() == 0){
            List<String> tagNames = Arrays.asList(
                    "SINGLE", "MULTI", "COOP", "MMO", "ISFREE", "FREETOPLAY", "PURCHASEAVAIL",
                    "CASUAL", "DARK", "CUTE", "MUSIC", "HUMOR", "COMEDY", "HORROR",
                    "STORYRICH", "RELAXING", "GORE", "SURVIVE", "STRATGY", "PUZZLE",
                    "SCI-FI", "FANTASY", "ACTION", "VIOLENT", "SHOOTER", "SPORT", "RACING",
                    "FARM", "SIMULATION", "BUILDING"
            );

            for (String tagName : tagNames) {
                Tag newTag = Tag.builder()
                        .tagId(tagName)
                        .build();

                tagRepository.save(newTag);
            }
        }
    }
}
