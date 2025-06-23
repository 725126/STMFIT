package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.catalina.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Favorite;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.UserByRepository;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/favorite")
public class FavoriteController {
    private final FavoriteRepository favoriteRepository;
    private final UserByRepository userByRepository;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/list")
    public String list(Model model, Principal principal) {

        log.info("list");
        String userId = principal.getName();

        UserBy user = userByRepository.findByUId(userId)
                .orElseThrow(() -> new RuntimeException("유저 없음"));

        List<Favorite> favoriteList = favoriteRepository.findByUser(user);

        // 즐겨찾기 수 Map<Long, Long>
        List<Object[]> countData = favoriteRepository.getFavoriteCountsGroupedByCommunity();
        Map<Long, Long> favoriteCountMap = countData.stream()
                .collect(Collectors.toMap(
                        obj -> (Long) obj[0],
                        obj -> (Long) obj[1]
                ));

        model.addAttribute("favorites", favoriteList);
        model.addAttribute("favoriteCountMap", favoriteCountMap);

        return "favorite/list";
    }
}
