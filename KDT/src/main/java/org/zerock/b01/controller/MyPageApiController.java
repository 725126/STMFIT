package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.service.PageService;

import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/api/myPage")
public class MyPageApiController {

    private final PageService pageService;;

    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<?> getMyPageTabData(PageRequestDTO pageRequestDTO) {
        PageResponseDTO<PostDTO> response = pageService.myPageWithAll(pageRequestDTO);
        List<Game> games = response.getDtoList().stream()
                .map(postDTO -> postDTO.getCommunityDTO().getGame())
                .toList();
        log.info("게임나오나확인 {}", games.get(0).getName());
        return ResponseEntity.ok(response);
    }
}
