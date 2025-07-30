package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.Favorite;
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.service.FavoriteService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final CommunityRepository communityRepository;
    private final CommunityUserRepository communityUserRepository;
    private final ModelMapper modelMapper;

    @Override
    public PageResponseDTO<CommunityUserDTO> getFavoritesPaged(Long cid, PageRequestDTO pageRequestDTO) {

        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("커뮤니티가 존재하지 않음"));

        pageRequestDTO.setStatus("unblocked");

        Page<Favorite> result = favoriteRepository.findFilteredFavorites(
                community,
                pageRequestDTO.getKeyword(),
                pageRequestDTO.getStatus(),
                pageRequestDTO.getBase0Pageable()
        );

        // ✅ 차단된 유저 목록
        Set<String> blockedIds = communityUserRepository.findAllByCommunity(community).stream()
                .filter(cu -> cu.getType() == CommunityUserType.BLOCKED)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        // ✅ 매니저 & 부매니저 ID 수집
        Set<String> excludedIds = communityUserRepository.findAllByCommunity(community).stream()
                .filter(cu -> cu.getType() == CommunityUserType.MANAGER || cu.getType() == CommunityUserType.SUB_MANAGER)
                .map(cu -> cu.getUser().getUId())
                .collect(Collectors.toSet());

        // ✅ DTO 변환 + 매니저/부매니저 제외
        List<CommunityUserDTO> dtoList = result.getContent().stream()
                .map(Favorite::getUser)
                .filter(user -> !excludedIds.contains(user.getUId())) // ← 제외 조건
                .map(user -> CommunityUserDTO.builder()
                        .nickname(user.getUName())
                        .userId(user.getUId())
                        .email(user.getUEmail())
                        .profileUrl(user.getUrl())
                        .regDate(user.getRegDate().toLocalDate().toString())
                        .blocked(blockedIds.contains(user.getUId()))
                        .build())
                .toList();
        return PageResponseDTO.fromZeroBased(pageRequestDTO, dtoList, (int) result.getTotalElements());
    }
}
