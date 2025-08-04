package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.service.UserByService;

@Log4j2
@RestController
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/point")
public class PointApiController {

    private final UserByService userByService;

    @GetMapping("/odd")
    public ResponseEntity<String> oddEven(@RequestParam("uId") String uId, @RequestParam("point") String point) {
        String result = userByService.oddPoint(uId, point);
        return ResponseEntity.ok(result);
    }
}
