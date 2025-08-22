package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
import org.zerock.b01.security.ManagerLimitExceededException;
import org.zerock.b01.service.CommunityUserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityUserServiceImpl implements CommunityUserService {
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final CommunityUserRepository communityUserRepository;

    private static final int MAX_MANAGERS = 5;
    private static final int MAX_SUB_MANAGERS = 10;

    @Override
    public void blockUser(Long communityId, String userId, String managerId) {

        log.info("communityId: {}, userId: {}, managerId: {}", communityId, userId, managerId);

        Community community = getCommunityWithAuthCheck(communityId, managerId);

        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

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
        Community community = getCommunityWithAuthCheck(communityId, managerId);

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

        Page<CommunityUser> pageResult =
                communityUserRepository.findBlockedUsersPaged(
                        community,
                        pageRequestDTO.getKeyword(),
                        CommunityUserType.BLOCKED,
                        pageRequestDTO.getBase0Pageable()
                );

        List<CommunityUserDTO> dtoList = pageResult.getContent().stream()
                .map(user -> CommunityUserDTO.builder()
                        .userId(user.getUser().getUId())
                        .nickname(user.getUser().getUName())
                        .email(user.getUser().getUEmail())
                        .profileUrl(user.getUser().getUrl())
                        .regDate(user.getRegDate().toLocalDate().toString())
                        .blocked(true)
                        .build())
                .toList();

        return PageResponseDTO.fromZeroBased(pageRequestDTO, dtoList, (int) pageResult.getTotalElements());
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

    @Override
    public boolean hasManagerRole(Long communityId, String userId) {
        CommunityUserType type = getUserType(communityId, userId);
        return type == CommunityUserType.MANAGER || type == CommunityUserType.SUB_MANAGER;
    }


    // 1. 부매니저 지정
    @Transactional
    public void promoteToSubManager(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId);
        UserBy target = getUserByEmail(email);

        // (A) 개인 한도(부매니저 5개) 먼저 체크 — 실패 시 어떤 변경도 없음
        assertSubManagerSlotAvailable(target);

        // (B) 커뮤니티 내 부매니저 수(최대 10명) 체크
        long subManagerCount = communityUserRepository.countByCommunityAndType(community, CommunityUserType.SUB_MANAGER);
        if (subManagerCount >= 10) {
            throw new IllegalStateException("부매니저는 최대 10명까지만 지정할 수 있습니다.");
        }

        upsertCommunityUser(community, target, CommunityUserType.SUB_MANAGER);
    }

    /** 개인 한도: 부매니저로 운영 중인 커뮤니티 수 < subManagerMax */
    private void assertSubManagerSlotAvailable(UserBy target) {
        long current = communityUserRepository.countByUserIdAndType(
                target.getUId(), CommunityUserType.SUB_MANAGER);
        if (current >= MAX_SUB_MANAGERS) {
            throw new IllegalStateException(
                    "해당 회원은 이미 부매니저로 운영 중인 커뮤니티가 " + current + "개입니다. " +
                            "개인별 부매니저 한도는 최대 " + MAX_SUB_MANAGERS + "개예요."
            );
        }
    }

    // 2. 부매니저 권한 해제
    @Transactional
    public void demoteToMember(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId);
        UserBy target = getUserByEmail(email);

        communityUserRepository.deleteByCommunityAndUser(community, target);
    }

    // 3. 매니저 권한 위임
    @Transactional
    public void delegateManager(Long communityId, String email, String managerId) {
        Community community = getCommunityWithAuthCheck(communityId, managerId);
        UserBy newManager = getUserByEmailOrId(email);
        UserBy oldManager = userByRepository.findById(managerId)
                .orElseThrow(() -> new IllegalArgumentException("기존 매니저를 찾을 수 없습니다."));

        // (1) 위임 대상자 매니저 한도 먼저 체크 — 실패 시 기존 매니저 강등 같은 부작용 없음
        assertManagerSlotAvailable(newManager);

        // (2) 기존 매니저 → SUB_MANAGER로 강등
        CommunityUser oldCU = communityUserRepository.findByCommunityAndUser(community, oldManager)
                .orElseThrow(() -> new IllegalStateException("기존 매니저 권한 정보를 찾을 수 없습니다."));
        oldCU.setType(CommunityUserType.SUB_MANAGER);
        communityUserRepository.save(oldCU);

        // (3) 새 매니저 → MANAGER로 갱신 또는 생성
        upsertCommunityUser(community, newManager, CommunityUserType.MANAGER);
    }

    private void assertManagerSlotAvailable(UserBy candidate) {
        long current = communityUserRepository.countByUserIdAndType(candidate.getUId(), CommunityUserType.MANAGER);
        if (current >= MAX_MANAGERS) {
            throw new ManagerLimitExceededException(
                    "해당 회원은 이미 매니저로 운영 중인 커뮤니티가 " + current + "개입니다. " +
                            "최대 " + MAX_MANAGERS + "개까지만 운영할 수 있어요."
            );
        }
    }

    @Transactional(readOnly = true)
    protected UserBy getUserByEmailOrId(String emailOrId) {
        return userByRepository.findByUEmail(emailOrId)
                .or(() -> userByRepository.findById(emailOrId))
                .orElseThrow(() -> new IllegalArgumentException("위임 대상 회원을 찾을 수 없습니다."));
    }

    // cid로 커뮤니티 조회 및 반환 & 매니저 권한 확인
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
