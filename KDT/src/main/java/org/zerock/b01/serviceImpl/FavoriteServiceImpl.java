package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.Favorite;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.service.FavoriteService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final CommunityRepository communityRepository;
    private final CommunityUserRepository communityUserRepository;

    @Override
    public PageResponseDTO<CommunityUserDTO> getFavoritesPaged(Long cid, PageRequestDTO pageRequestDTO) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("커뮤니티가 존재하지 않음"));

        Page<Favorite> result = favoriteRepository.findByCommunityWithSearch(
                community,
                pageRequestDTO.getKeyword(),
                pageRequestDTO.getBase0Pageable()
        );

        // 차단 목록 조회
        Set<String> blockedIds = communityUserRepository.findAllByCommunity(community).stream()
                .filter(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        List<CommunityUserDTO> dtoList = result.getContent().stream()
                .map(fav -> CommunityUserDTO.builder()
                        .nickname(fav.getUser().getUName())
                        .userId(fav.getUser().getUId())
                        .email(fav.getUser().getUEmail())
                        .regDate(fav.getRegDate().toLocalDate().toString())
                        .blocked(blockedIds.contains(fav.getUser().getUId()))
                        .build())
                .filter(user -> {
                    if ("blocked".equals(pageRequestDTO.getStatus())) return user.isBlocked();
                    if ("unblocked".equals(pageRequestDTO.getStatus())) return !user.isBlocked();
                    return true; // 전체
                })
                .toList();

        return PageResponseDTO.<CommunityUserDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(dtoList)
                .total((int) result.getTotalElements())
                .build();
    }

}
