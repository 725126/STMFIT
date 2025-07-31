package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.*;
import org.zerock.b01.service.PageService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/api/myPage")
public class MyPageApiController {

    private final PageService pageService;
    private final ModelMapper modelMapper;

    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<MyPageResponseWrapperDTO> getMyPageTabData(PageRequestDTO pageRequestDTO) {
        // myPageWithAll은 PageResponseDTO<PostDTO>를 반환
        PageResponseDTO<PostDTO> pageResponseDTO = pageService.myPageWithAll(pageRequestDTO);

        // postDTO 리스트를 List<Map<String, String>>으로 변환 (프론트엔드가 기대하는 형태)
        List<Map<String, String>> flattenedPostAndGameInfoList = pageResponseDTO.getDtoList().stream()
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

        // MyPageResponseWrapper 객체 생성 및 반환
        MyPageResponseWrapperDTO wrapperResponse = MyPageResponseWrapperDTO.builder()
                .pageResponse(pageResponseDTO)
                .dataList(flattenedPostAndGameInfoList)
                .build();

        return ResponseEntity.ok(wrapperResponse);
    }
}
