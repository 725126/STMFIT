package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.jsoup.Jsoup;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.zerock.b01.domain.Post;
import org.zerock.b01.dto.CommentDTO;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.CommentRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()") // && hasRole('ADMIN')
@RequestMapping("/myPage")
public class MyPageController {

    private final UserByService userByService;
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final CommunityService communityService;
    private final CommentService commentService;
    private final CommentRepository commentRepository;
    private final PostLikeService postLikeService;
    private final PostService postService;

    @GetMapping("/list")
    public void list(Model model, Authentication auth) {

        Object principal = auth.getPrincipal();

        UserByDTO userByDTO = null;

        if (auth instanceof UsernamePasswordAuthenticationToken) {
            // 스팀, 커스텀 유저디테일
            UserBySecurityDTO userDetails = (UserBySecurityDTO) principal;
            userByDTO = UserByDTO.builder()
                    .uId(userDetails.getUsername())
                    .uName(userDetails.getName())
                    .uEmail(userDetails.getUEmail())
                    // 필요한 필드들 추가
                    .build();

        } else if (auth instanceof OAuth2AuthenticationToken) {
            // 구글, 카카오 등 OAuth2User 처리
            org.springframework.security.oauth2.core.user.OAuth2User oauth2User = (org.springframework.security.oauth2.core.user.OAuth2User) principal;

            // 예: 카카오, 구글에서 제공하는 속성 파싱
            String uId = oauth2User.getName();
            userByDTO = userByService.findUserByDTO(uId);
        }

        if (userByDTO != null) {
            List<PostDTO> myPostDTOs = postRepository.findByUIdForPost(userByDTO.getUId()).stream().map(post -> {
                PostDTO dto = modelMapper.map(post, PostDTO.class);
                dto.setPId(post.getPid());
                dto.setCaId(post.getCategory().getCaId());
                dto.setTitle(Jsoup.parse(post.getTitle()).text());
                dto.setContent(Jsoup.parse(post.getContent()).text());
                dto.setWriter(post.getWriter());
                dto.setCategory(post.getCategory());
                dto.setCommentCount(commentRepository.findCommentCountByPostId(post.getPid()));
                dto.setThumbnailUrl(post.getCategory().getCommunity().getGame().getThumbnailUrl());
                dto.setTimeAgo(TimeService.calculateTimeAgo(post.getRegDate()));
                return dto;
            }).collect(Collectors.toList());

            List<CommunityDTO> myCommunities = communityService.findCreateCommunity(userByDTO.getUId());
            List<CommunityDTO> myFavoritesCommunity = communityService.findFavoritesCommunity(userByDTO.getUId());
            List<CommentDTO> myComments = commentService.getCommentsForUser(userByDTO.getUId());
            List<PostDTO> likePosts = postLikeService.findLikePostsByUserId(userByDTO.getUId());

            model.addAttribute("myFavorites", myFavoritesCommunity);
            model.addAttribute("myCommunity", myCommunities);
            model.addAttribute("myPost", myPostDTOs);
            model.addAttribute("myComment", myComments);
            model.addAttribute("likePost", likePosts);
        }
    }

    @GetMapping("/userPage/{pid}")
    public String userPage(@PathVariable("pid") Long pid, Model model) {
        UserByDTO userByDTO = userByService.findUserByPid(pid);
        List<PostDTO> postDTOs = postService.getPostByUId(userByDTO.getUId());
        List<CommentDTO> commentDTOS = commentService.getCommentsForUser(userByDTO.getUId());

        model.addAttribute("posts", postDTOs);
        model.addAttribute("userByDTO", userByDTO);
        model.addAttribute("comments", commentDTOS);
        return "myPage/userPage";
    }
}
