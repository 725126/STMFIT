package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.CommunityUserService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityUserServiceImpl implements CommunityUserService {
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final CommunityUserRepository communityUserRepository;

    @Override
    public void blockUser(Long communityId, String userId, String managerId) {

        log.info("communityId: {}, userId: {}, managerId: {}", communityId, userId, managerId);

        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        // 권한 체크
        if (!community.getCreator().getUId().equals(managerId)) {
            throw new AccessDeniedException("해당 커뮤니티의 관리자가 아닙니다.");
        }

        // 중복 차단 방지
        if (!communityUserRepository.existsByCommunityAndUser(community, user)) {
            communityUserRepository.save(CommunityUser.builder()
                    .community(community)
                    .user(user)
                    .type(CommunityUserType.BLOCKED)
                    .build());
        }
    }

    // 차단 해제
    @Override
    @Transactional
    public void unblockUser(Long communityId, String userId, String managerId) {
        // 1. 커뮤니티 조회
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));

        // 2. 관리자 권한 체크 먼저
        if (!community.getCreator().getUId().equals(managerId)) {
            throw new AccessDeniedException("해당 커뮤니티의 관리자가 아닙니다.");
        }

        // 3. 유저 조회
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        // 4. 커뮤니티-유저 정보 조회
        CommunityUser cu = communityUserRepository.findByCommunityAndUser(community, user)
                .orElseThrow(() -> new IllegalArgumentException("일치하는 유저가 없습니다."));

        // 5. 차단 상태인지 확인
        if (cu.getType() != CommunityUserType.BLOCKED) {
            throw new IllegalStateException("현재 차단 상태가 아닙니다.");
        }

        // 6. 삭제 (차단 해제)
        communityUserRepository.delete(cu);
    }

    @Override
    public boolean isBlocked(Long communityId, String userId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        return communityUserRepository.existsByCommunityAndUser(community, user);
    }

    public PageResponseDTO<CommunityUserDTO> getBlockedUsersPaged(Long cid, PageRequestDTO pageRequestDTO) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("[커뮤니티 차단 목록 페이징] 존재하지 않는 커뮤니티"));

        Pageable pageable = pageRequestDTO.getBase0Pageable();

        Page<CommunityUser> pageResult =
                communityUserRepository.findBlockedUsersPaged(
                        community,
                        pageRequestDTO.getKeyword() == null ? "" : pageRequestDTO.getKeyword(),
                        CommunityUserType.BLOCKED,
                        pageable
                );

        List<CommunityUserDTO> dtoList = pageResult.getContent().stream()
                .map(user -> CommunityUserDTO.builder()
                        .userId(user.getUser().getUId())
                        .nickname(user.getUser().getUName())
                        .email(user.getUser().getUEmail())
                        .regDate(user.getRegDate().toLocalDate().toString())
                        .blocked(true)
                        .build())
                .toList();

        return PageResponseDTO.<CommunityUserDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .dtoList(dtoList)
                .total(dtoList.size())
                .build();
    }

    @Override
    public CommunityUserType getUserType(Long communityId, String userId) {

        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 커뮤니티입니다."));

        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return communityUserRepository.findByCommunityAndUser(community, user)
                .map(CommunityUser::getType)
                .orElse(null);
    }

}
