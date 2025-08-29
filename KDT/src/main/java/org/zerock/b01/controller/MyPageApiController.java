package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.dto.*;
import org.zerock.b01.service.PageService;

import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/myPage")
public class MyPageApiController {

    private final PageService pageService;
    private final ModelMapper modelMapper;

    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<MyPageResponseWrapperDTO> getMyPageTabData(PageRequestDTO pageRequestDTO, Authentication auth) {

        String myPageListType = pageRequestDTO.getMyPageListType();
        PageResponseDTO<PostDTO> pageResponseDTO;
        PageResponseDTO<CommentDTO> pageResponseDTO2;
        MyPageResponseWrapperDTO wrapperResponse;
        List<Map<String, String>> flattenedDataList;

        String userManageUId = pageRequestDTO.getUId();

        if (!userManageUId.equals(auth.getName()) && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            // 관리자는 지정된 uId로 조회
            log.info("검색하려는 유저 아이디 확인 API: " + userManageUId);
        }

        if (myPageListType.equals("comments")) {
            pageResponseDTO2 = pageService.myPageCommentWithAll(pageRequestDTO);
            wrapperResponse = MyPageResponseWrapperDTO.builder()
                    .pageResponseComment(pageResponseDTO2)
                    .dataList(null)
                    .build();
        } else {
            pageResponseDTO = pageService.myPageWithAll(pageRequestDTO);

            if (pageResponseDTO.getDtoList() != null) {
                flattenedDataList = pageResponseDTO.getDtoList().stream()
                        .map(postDTO -> {
                            Map<String, String> postInfoMap = new HashMap<>();
                            postInfoMap.put("postId", String.valueOf(postDTO.getPId()));
                            postInfoMap.put("postTitle", postDTO.getTitle());
                            postInfoMap.put("postContent", postDTO.getContent());
                            postInfoMap.put("postTimeAgo", postDTO.getTimeAgo());
                            postInfoMap.put("postCommentCount", String.valueOf(postDTO.getCommentCount()));
                            postInfoMap.put("postThumbnailUrl", postDTO.getThumbnailUrl());

                            if (postDTO.getCommunityDTO() != null) {
                                postInfoMap.put("communityName", postDTO.getCommunityDTO().getName());
                                postInfoMap.put("communityUrl", postDTO.getCommunityDTO().getUrl());
                            }

                            GameDTO gameDTO = modelMapper.map(Objects.requireNonNull(postDTO.getCommunityDTO()).getGame(), GameDTO.class);

                            if (gameDTO != null) {
                                postInfoMap.put("gameAppid", gameDTO.getAppid());
                                postInfoMap.put("gameName", gameDTO.getName());
                                postInfoMap.put("gameThumbnailUrl", gameDTO.getThumbnailUrl());
                            } else {
                                postInfoMap.put("gameAppid", null);
                                postInfoMap.put("gameName", null);
                                postInfoMap.put("gameThumbnailUrl", null);
                            }
                            return postInfoMap;
                        })
                        .collect(Collectors.toList());

                wrapperResponse = MyPageResponseWrapperDTO.builder()
                        .pageResponse(pageResponseDTO)
                        .dataList(flattenedDataList)
                        .build();
            } else {
                wrapperResponse = null;
            }
        }

        return ResponseEntity.ok(wrapperResponse);
    }

    @PostMapping("/fix")
    @ResponseBody
    public ResponseEntity<String> fixUser(@RequestBody UserByDTO userByDTO) {
        pageService.fixUserService(userByDTO);
        return ResponseEntity.ok("프로필 수정이 완료되었습니다.");
    }
}
