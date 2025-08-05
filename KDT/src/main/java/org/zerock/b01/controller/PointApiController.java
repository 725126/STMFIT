package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zerock.b01.service.PointService;
import org.zerock.b01.service.UserByService;

@Log4j2
@RestController
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/point")
public class PointApiController {

    private final PointService pointService;

    @GetMapping("/odd")
    public ResponseEntity<String> oddEven(@RequestParam("uId") String uId,
                                          @RequestParam("point") String point,
                                          @RequestParam("betAmount") String betAmount) {
        String result = pointService.oddPoint(uId, betAmount, point);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/moneyCheck")
    public ResponseEntity<Boolean> moneyCheck(@RequestParam("uId") String uId,
                                              @RequestParam("betAmount") String betAmount) {
        Boolean result = pointService.moneyCheck(uId, betAmount);
        return ResponseEntity.ok(result);
    }
}
