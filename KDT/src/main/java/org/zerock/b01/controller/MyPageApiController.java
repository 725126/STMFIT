package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.service.PageService;

import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/api/myPage")
public class MyPageApiController {

    private final PageService pageService;;

    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<?> getMyPageTabData(
            PageRequestDTO pageRequestDTO
    ) {
        return ResponseEntity.ok(pageService.myPageWithAll(pageRequestDTO));
    }
}
