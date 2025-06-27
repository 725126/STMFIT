package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/myPage")
public class MyPageController {
    @GetMapping("/list")
    public void list() {
        log.info("list");
    }
}
