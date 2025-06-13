package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/community")
public class CommunityController {

    @GetMapping("/list")
    public void list() {
        log.info("list");
    }

    @GetMapping("/read")
    public void read() {
        log.info("read");
    }

    @GetMapping("/reply")
    public void reply() {
        log.info("reply");
    }

    @GetMapping("/write")
    public void write() {
        log.info("write");
    }

}
