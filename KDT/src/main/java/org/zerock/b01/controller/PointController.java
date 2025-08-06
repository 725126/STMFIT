package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.dto.PointRankDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.PointService;
import org.zerock.b01.service.UserByService;

import java.security.Principal;
import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/point")
public class PointController {

    private final UserByService userByService;
    private final PointService pointService;

    @ModelAttribute("userByDTO")
    public UserByDTO getUserByDTO(Authentication auth) {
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

        return userByDTO;
    }

    @GetMapping("/mainDesk")
    public void mainDesk() {
    }

    @GetMapping("/stock")
    public void stock() {
        log.info("stock");
    }

    @GetMapping("/odd-even")
    public void oddEven(Model model) {
        List<PointRankDTO> pointRankDTO = pointService.getDTOs();
        log.info("오드이븐테스트 {}", pointRankDTO);
        model.addAttribute("pointRankDTO", pointRankDTO);
    }
}
