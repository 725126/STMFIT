package org.zerock.b01.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.zerock.b01.domain.Notice;
import org.zerock.b01.domain.Post;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.NoticeService;
import org.zerock.b01.service.UserByService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Controller
@ControllerAdvice
@RequiredArgsConstructor
public class AllOfDataController {

    private final UserByService userByService;
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;


    @Value("${org.zerock.upload.image}")
    private String imgPath;

    @ModelAttribute
    public void Profile(Model model, Authentication auth, HttpServletRequest request) {
        String imgPath = this.imgPath;
        String logoPath = imgPath.endsWith("/") ? imgPath + "logo-transparent.png" : imgPath + "/logo-transparent.png";
        String defaultPath = imgPath.endsWith("/") ? imgPath + "default.png" : imgPath + "/default.png";
        model.addAttribute("imgPath", imgPath);
        model.addAttribute("logo", logoPath);
        model.addAttribute("default", defaultPath);

        if (auth == null || !auth.isAuthenticated()) {
            log.info("test1 ");
            // 로그인 안 된 상태면
            model.addAttribute("userByDTO", null);
            return;
        }

        Object principal = auth.getPrincipal();

        UserByDTO userByDTO = null;

        if (auth instanceof UsernamePasswordAuthenticationToken) {
            // 스팀, 커스텀 유저디테일
            UserBySecurityDTO userDetails = (UserBySecurityDTO) principal;
            userByDTO = UserByDTO.builder()
                    .uId(userDetails.getUsername())
                    .uName(userDetails.getName())
                    .uEmail(userDetails.getUEmail())
                    // 필요한 필드들 추가
                    .build();

        } else if (auth instanceof OAuth2AuthenticationToken) {
            // 구글, 카카오 등 OAuth2User 처리
            org.springframework.security.oauth2.core.user.OAuth2User oauth2User = (org.springframework.security.oauth2.core.user.OAuth2User) principal;

            // 예: 카카오, 구글에서 제공하는 속성 파싱
            String uId = oauth2User.getName();
            userByDTO = userByService.findUserByDTO(uId);
        }

        if (userByDTO != null) {
            List<Post> myPost = postRepository.findByUIdForPost(userByDTO.getUId());
            List<PostDTO> myPostDTOs = myPost.stream().map(post -> {
                PostDTO dto = modelMapper.map(post, PostDTO.class);
                dto.setCaId(post.getPid());
                dto.setTitle(post.getTitle());
                dto.setContent(post.getContent());
                dto.setWriter(post.getWriter());
                dto.setCategory(post.getCategory());
                dto.setThumbnailUrl(post.getCategory().getCommunity().getGame().getThumbnailUrl());
                dto.setTimeAgo(calculateTimeAgo(post.getRegDate()));
                return dto;
            }).collect(Collectors.toList());

            model.addAttribute("myPost", myPostDTOs);
            model.addAttribute("userByDTO", userByDTO);
        }
    }

    // 전화번호 포맷팅 메서드
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber.length() == 11) {
            // 01012341234 -> 010-1234-1234
            return phoneNumber.substring(0, 3) + "-" + phoneNumber.substring(3, 7) + "-" + phoneNumber.substring(7);
        }
        return phoneNumber;  // 예외적인 경우 그대로 반환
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

    public static String calculateTimeAgo(LocalDateTime regDate) {
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(regDate, now);

        if (duration.toMinutes() < 1) {
            return "방금 전";
        } else if (duration.toHours() < 1) {
            return duration.toMinutes() + "분 전";
        } else if (duration.toHours() < 24) {
            return duration.toHours() + "시간 전";
        } else {
            return duration.toDays() + "일 전";
        }
    }
}
