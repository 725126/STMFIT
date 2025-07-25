package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.service.PageService;

import java.util.List;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/api/myPage")
public class MyPageApiController {

    private final PageService pageService;;

//    @GetMapping("/{tab}/{uId}")
//    public List<?> getMyPageTabData(
//            @PathVariable("tab") String tab,
//            @PathVariable("uId") String uId,
//            @RequestParam(defaultValue = "1") int page) {
//
//        int pageSize = 10; // 고정값 또는 프론트에서 받아올 수도 있음
//        int offset = (page - 1) * pageSize;
//
//        switch (tab) {
//            case "posts":
//                return pageService.getMyPosts(uId, offset, pageSize);
//            case "comment":
//                return pageService.getMyComments(uId, offset, pageSize);
//            case "likePost":
//                return pageService.getMyLikedPosts(uId, offset, pageSize);
//            case "favorite":
//                return pageService.getMyFavorites(uId, offset, pageSize);
//            default:
//                throw new IllegalArgumentException("Unknown tab type: " + tab);
//        }
//    }
}
