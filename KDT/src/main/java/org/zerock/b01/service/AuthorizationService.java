package org.zerock.b01.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.UserByRepository;

import java.util.Optional;

@Component("authService")
@RequiredArgsConstructor
public class AuthorizationService {
    private final CommunityUserRepository communityUserRepository;
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final FavoriteRepository favoriteRepository;

    public boolean isManager(Long cid, String uid) {
        Community community = communityRepository.findById(cid).orElse(null);
        UserBy user = userByRepository.findById(uid).orElse(null);

        if (community == null || user == null) return false;

        return communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> cu.getType() == CommunityUserType.MANAGER)
                .orElse(false);
    }

    public boolean isManagerOrSubManager(Long cid, String uid) {
        Community community = communityRepository.findById(cid)
                .orElse(null);
        UserBy user = userByRepository.findById(uid)
                .orElse(null);

        if (community == null || user == null) return false;

        return communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> {
                    CommunityUserType type = cu.getType();
                    return type == CommunityUserType.MANAGER || type == CommunityUserType.SUB_MANAGER;
                })
                .orElse(false);
    }

    public boolean isManagerOrSubManagerByAppid(String appid, String uid) {
        Optional<Community> opt = communityRepository.findByGame_Appid(appid);
        if (opt.isEmpty()) return false;

        Community community = opt.get();
        UserBy user = userByRepository.findById(uid).orElse(null);
        if (user == null) return false;

        return communityUserRepository.findByCommunityAndUser(community, user)
                .map(cu -> {
                    CommunityUserType type = cu.getType();
                    return type == CommunityUserType.MANAGER || type == CommunityUserType.SUB_MANAGER;
                })
                .orElse(false);
    }

    public boolean isFavoriteAndNotBlocked(Long cid, String uid) {
        Community community = communityRepository.findById(cid).orElse(null);
        UserBy user = userByRepository.findById(uid).orElse(null);

        if (community == null || user == null) return false;

        // 차단 여부 확인
        Optional<CommunityUser> cuOpt = communityUserRepository.findByCommunityAndUser(community, user);
        if (cuOpt.isPresent() && cuOpt.get().getType() == CommunityUserType.BLOCKED) {
            return false;
        }

        // 즐겨찾기 여부 확인
        return favoriteRepository.existsByUserAndCommunity(user, community);
    }

}
