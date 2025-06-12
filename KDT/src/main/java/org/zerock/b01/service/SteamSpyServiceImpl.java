package org.zerock.b01.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.*;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.reflect.TypeToken;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.zerock.b01.domain.Developer;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Tag;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDetailDTO;
import org.zerock.b01.repository.DeveloperRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.TagRepository;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class SteamSpyServiceImpl implements SteamSpyService {

    private final TagRepository tagRepository;
    private final GameRepository gameRepository;
    private final DeveloperRepository developerRepository;

    @Autowired
    private OkHttpClient httpClient;

    private static final String WEB_URL_ALL = "https://api.steampowered.com/ISteamApps/GetAppList/v2/";
    private static final String SPY_URL = "https://steamspy.com/api.php?request=";
    private WebClient webClient = WebClient.builder()
            .exchangeStrategies(ExchangeStrategies.builder()
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 최대 10MB
                    .build())
            .baseUrl("https://steamspy.com/api.php")
            .build();


    // SteamSpy API에서 태그별 인기 게임 리스트 가져오기
    public String getGamesByTagForPopular(String tag) {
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

    public void parseAndPrintGames(String json) {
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

    public List<SteamGameDTO> viewTop100In2Weeks(){
        String json = fetchSteamSpyData("top100in2weeks");
        return parseGameListFromJson(json);
    }

    public List<SteamGameDTO> getTop100Forever(){
        String json = fetchSteamSpyData("top100forever");
        return parseGameListFromJson(json);
    }

    public List<SteamGameDTO> getTop100Owned(){
        String json = fetchSteamSpyData("top100owned");
        return parseGameListFromJson(json);
    }

    public List<SteamGameDTO> getGamesByTag(String tag){
        String json = fetchSteamSpyData("tag&tag=" + tag.replace(" ", "+"));
        return parseGameListFromJson(json);
    }

    public SteamGameDTO getGameDetail(String appid){
        String json = fetchSteamSpyData("appdetails&appid=" +
                appid +
                "&cc=KR" +
                "&l=korean");
        return parseSingleGameFromJson(json);
    }

    public SteamGameDetailDTO getGameDetailStore(String gameid){
        String url = "https://store.steampowered.com/api/appdetails?" +
                "appids=" + gameid +
                "&cc=KR" +
                "&l=korean";

        String json = null;
        try {
            json = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // block()으로 동기 호출로 만듦
        } catch (Exception e) {
            log.error("Steam Store API error: {}", e.getMessage());
            json = "{}";
        }

        SteamGameDetailDTO gameDetail = null;
        try {
            ObjectMapper mapper = new ObjectMapper();

            // 명확하게 Map 타입을 명시
            Map<String, AppDetailsWrapper> map = mapper.readValue(json, new TypeReference<Map<String, AppDetailsWrapper>>() {});

            AppDetailsWrapper wrapper = map.get(gameid);
            if (wrapper != null && wrapper.isSuccess()) {
                gameDetail = wrapper.getData();

                // 받은 gameid를 int로 변환해 appid에 직접 세팅
                gameDetail.setAppid(Integer.parseInt(gameid));
            } else {
                log.warn("API 호출 성공했으나 게임 데이터 없음 or 실패: appid={}", gameid);
            }
        } catch (Exception e) {
            log.error("Steam Store API 상세 JSON 파싱 오류: {}", e.getMessage());
        }

        return gameDetail;
    }

    public Game detailToEntity(SteamGameDetailDTO dto){
        if(dto == null) return null;

        return Game.builder()
                .appId(String.valueOf(dto.getAppid()))
                .name(dto.getName())
                .thumbnailUrl(dto.getHeader_image())
                .steamUrl("https://store.steampowered.com/app/" + dto.getAppid())
                .recommendations(dto.getRecommendations() != null ? dto.getRecommendations().getTotal() : null)
                .price(dto.getPrice_overview() != null ? dto.getPrice_overview().getFinalPrice()/100 : null)
                .discountPercent(dto.getPrice_overview() != null ? dto.getPrice_overview().getDiscount_percent() : null)
                .releaseDate(dto.getRelease_date() != null ? dto.getRelease_date().getDate() : null)
                .supported_languages(dto.getSupported_languages() != null && dto.getSupported_languages().toLowerCase().contains("korean"))
                .developers(toDeveloperSet(dto.getDevelopers()))
                .tags(toTagSet(dto)) // ⬅️ Category + Genre 기반 태그
                .build();
    }

    // 전체 게임 목록
    public void getAllGames() throws IOException {
        List<String> allOfGameIds = fetchAllAppIds();

//        List<String> allOfGameIds = fetchAllAppIds()
//                .stream()
//                .limit(100)  // 상위 100개만 처리
//                .toList();   // Java 16 이상, 아니면 .collect(Collectors.toList());

        for (String gameId : allOfGameIds) {
            if (Thread.currentThread().isInterrupted()) {
                log.warn("Thread interrupted. Stopping game fetch loop.");
                break;
            }

            SteamGameDetailDTO detailDTO = getGameDetailStore(gameId);
            Game gameEntity = detailToEntity(detailDTO);

            if (gameEntity != null) {
                gameRepository.save(gameEntity);
            } else {
                log.warn("Game entity is null for gameId: {}", gameId);
            }

            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 인터럽트 상태 복구
                log.warn("Sleep interrupted for appId={}", gameId);
                break;
            }
        }
    }

    private String fetchSteamSpyData(String query) {
        String url = SPY_URL + query;

        try {
            log.info("Requesting SteamSpy API: {}", url);

            // WebClient로 GET 요청하고 응답을 String으로 받음 (block()으로 동기처리)
            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // 결과가 올 때까지 기다림
        } catch (Exception e) {
            log.error("SteamSpy API error: {}", e.getMessage());
            return "{}"; // 빈 JSON으로 fallback
        }
    }

    public List<String> fetchAllAppIds() throws IOException {
        Request request = new Request.Builder()
                .url(WEB_URL_ALL)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Steam API 호출 실패: " + response.code());
            }

            String json = response.body().string();
            JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
            JsonArray apps = jsonObject.getAsJsonObject("applist").getAsJsonArray("apps");

            List<String> appIdList = new ArrayList<>();
            for (JsonElement element : apps) {
                JsonObject app = element.getAsJsonObject();
                String appId = app.get("appid").getAsString();
                appIdList.add(appId);
            }

            return appIdList;
        }
    }

    @Data
    public static class AppDetailsWrapper {
        private boolean success;
        private SteamGameDetailDTO data;
    }

    private List<SteamGameDTO> parseGameListFromJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // JSON 전체를 Map<String, SteamGameDTO> 형태로 파싱
            Map<String, SteamGameDTO> gameMap = mapper.readValue(
                    json,
                    new TypeReference<>() {}
            );

            return new ArrayList<>(gameMap.values()); // 값만 리스트로 추출
        } catch (Exception e) {
            log.error("JSON 파싱 오류: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private SteamGameDTO parseSingleGameFromJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, SteamGameDTO.class);
        } catch (Exception e) {
            log.error("JSON 단일 게임 파싱 오류: {}", e.getMessage());
            return null;
        }
    }


    private Set<Developer> toDeveloperSet(List<String> devs) {
        if (devs == null) return Set.of();

        Set<Developer> devSet = new HashSet<>();
        for (String name : devs) {
            Developer developer = developerRepository.findByName(name)
                    .orElseGet(() -> developerRepository.save(Developer.builder().name(name).build()));
            devSet.add(developer);
        }
        return devSet;
    }

    private Set<Tag> toTagSet(SteamGameDetailDTO dto) {
        Set<Tag> tagSet = new HashSet<>();
        if (dto.getCategories() != null) {
            for (SteamGameDetailDTO.Category cat : dto.getCategories()) {
                Tag tag = tagRepository.findById(cat.getDescription())
                        .orElseGet(() -> tagRepository.save(Tag.builder().tagId(cat.getDescription()).build()));
                tagSet.add(tag);
            }
        }
        return tagSet;
    }
}
