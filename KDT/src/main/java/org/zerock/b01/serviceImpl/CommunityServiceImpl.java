package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.DiscordService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    private final CommunityRepository communityRepository;
    private final GameRepository gameRepository;
    private final UserByRepository userByRepository;
    private final CategoryRepository categoryRepository;
    private final CommunityUserRepository communityUserRepository;
    private final DiscordService discordService;

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "공지", "자유", "파티", "정보", "공략", "질문", "팬아트", "건의"
    );

    @Override
    public String createCommunity(CommunityDTO dto, String loginUid) {
        Game game = gameRepository.findById(dto.getAppid())
                .orElseThrow(() -> new IllegalArgumentException("게임 없음"));

        if (communityRepository.existsByGame(game)) {
            throw new IllegalStateException("이미 존재하는 커뮤니티입니다");
        }

        UserBy user = userByRepository.findById(loginUid)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        String url = "/community/list/" + game.getAppid();

        String inviteUrl = dto.isDiscordLinked() ? dto.getInviteUrl() : null;

        // 커뮤니티 저장
        Community community = Community.builder()
                .name(dto.getName())
                .url(url)
                .game(game)
                .creator(user)
                .discordLinked(dto.isDiscordLinked())
                .inviteUrl(inviteUrl) // 초대링크 저장
                .build();

        Community savedCommunity = communityRepository.save(community);

        // 커뮤니티 유저 정보 저장
        CommunityUser manager = CommunityUser.builder()
                .community(savedCommunity)
                .user(user)
                .type(CommunityUserType.MANAGER)
                .build();

        communityUserRepository.save(manager);

        // 기본 카테고리 저장
        List<Category> categories = new ArrayList<>();
        for (int i = 0; i < DEFAULT_CATEGORIES.size(); i++) {
            categories.add(Category.builder()
                    .caName(DEFAULT_CATEGORIES.get(i))
                    .sortOrder(i) // 정렬 순서
                    .community(community)
                    .build());
        }
        categoryRepository.saveAll(categories);

        return savedCommunity.getUrl();
    }

    @Override
    public void renameCommunity(Long cid, String newName) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("[커뮤니티 이름 수정] 존재하지 않는 커뮤니티입니다."));

        community.changeName(newName);
        communityRepository.save(community);
    }

    @Override
    @Transactional
    public void updateInviteUrl(String inviteUrl, Long communityId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("[초대 링크 수정] 존재하지 않는 커뮤니티입니다."));

        // 초대링크 저장
        community.changeInviteUrl(inviteUrl);

        // 비어있으면 연동 해제
        if (inviteUrl == null || inviteUrl.trim().isEmpty()) {
            community.changeDiscordLinked(false);
        } else {
            community.changeDiscordLinked(true);
        }

        communityRepository.save(community);
    }

}
