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

    // 1. 부매니저 지정
    @Transactional
    @Override
    public void promoteToSubManager(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId);
        UserBy target = getUserByEmail(email);

        upsertCommunityUser(community, target, CommunityUserType.SUB_MANAGER);
    }

    // 2. 부매니저 권한 해제
    @Transactional
    @Override
    public void demoteToMember(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId); // 매니저 권한 체크 포함
        UserBy target = getUserByEmail(email); // 이메일로 대상 유저 조회

        // 1. 해당 유저가 커뮤니티에 속해있는지 확인
        CommunityUser cu = communityUserRepository.findByCommunityAndUser(community, target)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저는 이 커뮤니티의 구성원이 아닙니다."));

        // 2. 해당 유저가 부매니저인지 확인
        if (cu.getType() != CommunityUserType.SUB_MANAGER) {
            throw new IllegalArgumentException("해당 유저는 부매니저가 아닙니다.");
        }

        // 3. 삭제 수행
        communityUserRepository.delete(cu);
    }


    // 3. 매니저 권한 위임
    @Transactional
    @Override
    public void delegateManager(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId);
        UserBy newManager = getUserByEmail(email);
        UserBy oldManager = userByRepository.findById(managerId)
                .orElseThrow(() -> new RuntimeException("기존 매니저 없음"));

        // 기존 매니저 → SUB_MANAGER로 강등
        CommunityUser oldCU = communityUserRepository.findByCommunityAndUser(community, oldManager)
                .orElseThrow();
        oldCU.setType(CommunityUserType.SUB_MANAGER);
        communityUserRepository.save(oldCU);

        // 새 매니저 → MANAGER로 갱신 or 생성
        upsertCommunityUser(community, newManager, CommunityUserType.MANAGER);
    }

    private Community getCommunityWithAuthCheck(Long cid, String managerId) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티 없음"));

        UserBy user = userByRepository.findById(managerId)
                .orElseThrow(() -> new IllegalArgumentException("유저 정보 없음"));

        boolean isManager = communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER)
                .orElse(false);

        if (!isManager) {
            throw new AccessDeniedException("매니저 권한 없음");
        }

        return community;
    }

    private UserBy getUserByEmail(String email) {
        return userByRepository.findByUEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));
    }

    private void upsertCommunityUser(Community community, UserBy user, CommunityUserType type) {
        CommunityUser cu = communityUserRepository.findByCommunityAndUser(community, user)
                .orElse(CommunityUser.builder()
                        .community(community)
                        .user(user)
                        .build());
        cu.setType(type);
        communityUserRepository.save(cu);
    }

}
