package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/point")
public class PointController {

    @GetMapping("/stock")
    public void stock() {
        log.info("stock");
    }

    @GetMapping("/odd-even")
    public void oddEven() {
        log.info("odd-even");
    }
}
