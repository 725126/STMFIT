package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.PageService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class PageServiceImpl implements PageService {

    private final GameRepository gameRepository;
    private final PostRepository postRepository;
    private final CommunityBlockRepository communityBlockRepository;
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final CommunityUserRepository communityUserRepository;

    @Override
    public PageResponseDTO<GameDTO> gameListWithAll(PageRequestDTO pageRequestDTO){
        String [] types = pageRequestDTO.getTypes();
        String keyword = pageRequestDTO.getKeyword();
        String appId = pageRequestDTO.getAppId();
        String name = pageRequestDTO.getGameName();
        String thumbnailUrl = pageRequestDTO.getThumbnailUrl();
        String gameUrl = pageRequestDTO.getGameUrl();
        String demo = pageRequestDTO.getDemo();
        String rating = pageRequestDTO.getRating();
        String reviewScore = pageRequestDTO.getReviewScore();
        String reviewCount = pageRequestDTO.getReviewCount();
        String price = pageRequestDTO.getPrice();
        String originalPrice = pageRequestDTO.getOriginalPrice();
        String discount = pageRequestDTO.getDiscount();
        String releaseDate = pageRequestDTO.getReleaseDate();
        String modDate = pageRequestDTO.getModDate();
        String regDate = pageRequestDTO.getRegDate();
        String developer = pageRequestDTO.getDeveloper();
        boolean communityCheck = pageRequestDTO.isCommunityCheck();
        boolean koreanSupport = pageRequestDTO.isKoreanSupport();
        String sort = pageRequestDTO.getSort();
        String status = pageRequestDTO.getStatus();
        Set<String> tags = pageRequestDTO.getTags();

        Pageable pageable = pageRequestDTO.getPageable("regDate");

        Page<GameDTO> result = gameRepository
                .gameSearchWithAll(types, keyword, appId, name, thumbnailUrl, gameUrl,
                demo, rating, reviewScore, reviewCount, price, originalPrice,
                        discount, releaseDate, modDate, regDate,
                        developer, communityCheck, koreanSupport, tags, sort, status, pageable);

        return PageResponseDTO.<GameDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(result.getContent())
                .total((int)result.getTotalElements())
                .build();
    }

    @Override
    public PageResponseDTO<PostDTO> myPageWithAll(PageRequestDTO pageRequestDTO){
        String [] types = pageRequestDTO.getTypes();
        String keyword = pageRequestDTO.getKeyword();
        String myPageListType = pageRequestDTO.getMyPageListType();
        String uId = pageRequestDTO.getUId();

        Pageable pageable = pageRequestDTO.getPageable("regDate");

        Page<PostDTO> result = postRepository
                .myPageSearchWithAll(types, keyword, myPageListType, uId, pageable);

        return PageResponseDTO.<PostDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(result.getContent()) // 이 리스트 안의 각 PostDTO는 이미 categoryDTO 값을 가지고 있습니다.
                .total((int)result.getTotalElements())
                .build();
    }

    @Override
    public PageResponseDTO<CommentDTO> myPageCommentWithAll(PageRequestDTO pageRequestDTO){
        String [] types = pageRequestDTO.getTypes();
        String keyword = pageRequestDTO.getKeyword();
        String myPageListType = pageRequestDTO.getMyPageListType();
        String uId = pageRequestDTO.getUId();

        Pageable pageable = pageRequestDTO.getPageable("regDate");

        Page<CommentDTO> result = postRepository
                .commentSearchWithAll(types, keyword, myPageListType, uId, pageable);

        return PageResponseDTO.<CommentDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(result.getContent()) // 이 리스트 안의 각 PostDTO는 이미 categoryDTO 값을 가지고 있습니다.
                .total((int)result.getTotalElements())
                .build();
    }

//    @Override
//    public Page<CommunityBlockDTO> getCommunityBlockList(int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by("cbId").descending());
//
//        return communityBlockRepository.findAllCommunity(pageable)
//                .map(CommunityBlockDTO::fromEntity); // DTO 변환
//    }

    @Override
    public Page<CommunityDTO> getCommunityList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cId").descending());

        return communityRepository.findAllCommunity(pageable)
                .map(community ->{
                    CommunityDTO dto = CommunityDTO.fromEntity(community);
                    dto.setManagerName(communityUserRepository.findCommunityManager(community.getCId()));
                    return dto;
                });
    }

    @Override
    public Page<UserByDTO> getUserList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("uId").descending());

        return userByRepository.findAllUser(pageable)
                .map(UserByDTO::fromEntity); // DTO 변환
    }

    @Override
    public void fixUserService(UserByDTO userByDTO) {
        UserBy user = userByRepository.findUserByUId(userByDTO.getUId()).orElseThrow();
        user.setFixUser(userByDTO.getUName(), userByDTO.getBirthday(), userByDTO.getGender());
        userByRepository.save(user);
    }
}
