package org.zerock.b01.serviceImpl;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.GameService;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class SchedulerService {
    private final GameService gameService;
    private final GameRepository gameRepository; // 내 DB 접근용
    private final RestTemplate restTemplate;


//    @Scheduled(cron = "0 0 3 * * *")  // 매일 새벽 3시에 실행 (서버 시간 기준)
//    public void updateSteamDataDaily() {
//        try {
//            List<String> updateAppIds = checkAndUpdateNewApps();
//            if (!updateAppIds.isEmpty()) {
//                for (String appId : updateAppIds) {
//                    gameService.updateGameData(appId, false);
//                    try {
//                        Thread.sleep(1000);  // 1초 딜레이
//                    } catch (InterruptedException e) {
//                        Thread.currentThread().interrupt(); // 인터럽트 상태 복구
//                        log.error("Sleep interrupted", e);
//                    }
//                }
//            }
//            log.info("Steam 데이터 일일 업데이트 완료: {}", java.time.LocalDate.now());
//        } catch (Exception e) {
//            log.error("Steam 데이터 업데이트 중 오류 발생", e);
//        }
//    }


    public List<String> checkAndUpdateNewApps() {
        // 1. Steam 전체 앱 리스트 API 호출
        String url = "https://api.steampowered.com/ISteamApps/GetAppList/v2/";

        SteamAppListResponse response = restTemplate.getForObject(url, SteamAppListResponse.class);

        if (response == null || response.getApplist() == null) {
            log.info("Steam 앱 리스트 API 호출 실패 또는 빈 결과");
            return Collections.emptyList(); // null 대신 빈 리스트 반환 권장
        }

        List<SteamApp> allApps = response.getApplist().getApps();

        // 2. DB에 이미 있는 appid 목록 조회
        List<String> existingAppIds = gameRepository.findAllAppIds(); // String 리스트 반환, 구현 필요
        Set<String> existingAppIdSet = new HashSet<>(existingAppIds);

        // 3. DB에 없는 신규 appid 필터링
        List<String> newAppIds = allApps.stream()
                .map(SteamApp::getAppid)
                .filter(appid -> !existingAppIdSet.contains(appid))
                .collect(Collectors.toList());

        if (newAppIds.isEmpty()) {
            log.info("신규 앱 없음");
            return Collections.emptyList();
        }

        return newAppIds;
    }


    // SteamAppListResponse, SteamApp 클래스 선언 (필요에 따라 별도 파일로 분리 가능)
    @Data
    public static class SteamAppListResponse {
        private AppList applist;
    }

    @Data
    public static class AppList {
        private List<SteamApp> apps;
    }

    @Data
    public static class SteamApp {
        private String appid;
        private String name;
    }
}
