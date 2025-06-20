package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Log4j2
@Controller
@RequiredArgsConstructor
@RequestMapping("/game")
public class GameController {
    @GetMapping("/list")
    public void list() {
        log.info("list");
    }

    @GetMapping("/create")
    public String create(@RequestParam(required = false) String appid,
                       @RequestParam(required = false) String name,
                       Model model) {
        log.info("create");

        model.addAttribute("appid", appid);
        model.addAttribute("name", name);

        return "game/create";
    }
}
