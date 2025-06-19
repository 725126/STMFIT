package org.zerock.b01.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.zerock.b01.dto.CalendarDTO;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.GameService;
import org.zerock.b01.service.SteamService;
import org.zerock.b01.service.UserByService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/homePage")
public class HomePageController {

    private final UserByService userByService;
    private final PasswordEncoder passwordEncoder;
    private final UserByRepository userByRepository;
    private final SteamService steamService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final GameService gameService;

    @GetMapping("/main")
    public void main(Model model) {
        List<GameDTO> gameDTOResents = gameService.getGameDTOsForMonth();
        List<GameDTO> gameDTOs = gameService.getGameDTOsForPopular();

        model.addAttribute("gameDTOResents", gameDTOResents);
        model.addAttribute("gameDTOs", gameDTOs);
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {

        if (authentication != null && authentication.isAuthenticated()) {
            log.info("이미 로그인된 사용자 접근 차단");
            return "redirect:/homePage/main";
        } else {
            return "homePage/login";
        }
    }

    @GetMapping("/login/steam")
    public String redirectToSteamLogin() {
        String steamLoginUrl = steamService.generateSteamLoginUrl(); // OpenID 로그인 URL 생성
        return "redirect:" + steamLoginUrl;
    }

    @GetMapping("/login/steam/callback")
    public String handleSteamLogin(
            @RequestParam("openid.claimed_id") String claimedId,
            HttpServletRequest request
    ) {
        String steamId = steamService.extractSteamIdFromClaimedId(claimedId); // 64비트 Steam ID
        UserByDTO userByDTO = steamService.getSteamUserProfile(steamId);

        // Spring Security 인증 처리
        UserBySecurityDTO userDetails = userByService.loadUserBySteamId(steamId); // UserDetails 구현체
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        // SecurityContext에 저장
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 세션에도 저장해서 인증 유지
        request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());

        // 세션 저장 or JWT 발급 등
        return "redirect:/homePage/main"; // 로그인 후 리디렉션
    }

    @Component("custom") // 이 이름으로 템플릿에서 접근 가능
    public class DateUtils {

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        public long dateDiffFromNow(String dateStr) {
            try {
                LocalDate date = LocalDate.parse(dateStr, FORMATTER);
                return ChronoUnit.DAYS.between(date, LocalDate.now());
            } catch (DateTimeParseException e) {
                return 0; // 혹은 -1로 오류 표시
            }
        }

        public String formatDate(String dateStr, String pattern) {
            try {
                LocalDate date = LocalDate.parse(dateStr, FORMATTER);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return date.format(formatter);
            } catch (DateTimeParseException e) {
                return "";
            }
        }
    }
}
