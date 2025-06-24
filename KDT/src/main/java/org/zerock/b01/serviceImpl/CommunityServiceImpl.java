package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.DiscordService;

@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    private final CommunityRepository communityRepository;
    private final GameRepository gameRepository;
    private final UserByRepository userByRepository;
    private final DiscordService discordService;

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

        Community community = Community.builder()
                .name(dto.getName())
                .url(url)
                .game(game)
                .creator(user)
                .discordLinked(dto.isDiscordLinked())
                .inviteUrl(inviteUrl) // 초대링크 저장
                .build();

        return communityRepository.save(community).getUrl();
    }


    @Override
    public void renameCommunity(Long cid, String newName) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티를 찾을 수 없습니다."));

        community.changeName(newName);
        communityRepository.save(community);
    }
}
