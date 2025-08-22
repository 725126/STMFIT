package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.dto.RestoreResult;
import org.zerock.b01.repository.*;
import org.zerock.b01.service.CommunityService;
import org.zerock.b01.service.DiscordService;
import org.zerock.b01.service.TimeService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    private final CommunityRepository communityRepository;
    private final GameRepository gameRepository;
    private final UserByRepository userByRepository;
    private final CategoryRepository categoryRepository;
    private final CommunityUserRepository communityUserRepository;
    private final DiscordService discordService;
    private final PostRepository postRepository;

    private static final int MAX_MANAGERS = 3;

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "공지", "자유", "공략", "질문"
    );

    private final ModelMapper modelMapper;
    private final FavoriteRepository favoriteRepository;

    @Override
    public String createCommunity(CommunityDTO dto, String loginUid) {
        // 1) 필수 엔티티 조회
        Game game = gameRepository.findById(dto.getAppid())
                .orElseThrow(() -> new IllegalArgumentException("게임 없음"));

        UserBy user = userByRepository.findById(loginUid)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        // 2) 동일 게임으로 이미 커뮤니티 존재하는지
        if (communityRepository.existsByGame(game)) {
            throw new IllegalStateException("이미 존재하는 커뮤니티입니다");
        }

        // 3) 매니저 한도 체크
        long managerCount = communityUserRepository.countByUserIdAndType(loginUid, CommunityUserType.MANAGER);
        if (managerCount >= MAX_MANAGERS) {
            throw new IllegalStateException("개인이 운영 가능한 커뮤니티(매니저) 최대 개수(" + MAX_MANAGERS + "개)를 초과했습니다.");
        }

        String url = "/community/list/" + game.getAppid();

        String inviteUrl = dto.isDiscordLinked() ? dto.getInviteUrl() : null;

        // 4) 커뮤니티 생성 및 저장
        Community community = Community.builder()
                .name(dto.getName())
                .url(url)
                .game(game)
                .creator(user)
                .discordLinked(dto.isDiscordLinked())
                .inviteUrl(inviteUrl) // 초대링크 저장
                .build();

        Community savedCommunity = communityRepository.save(community);

        // 5) 생성자 → 커뮤니티 매니저로 등록
        CommunityUser manager = CommunityUser.builder()
                .community(savedCommunity)
                .user(user)
                .type(CommunityUserType.MANAGER)
                .build();

        communityUserRepository.save(manager);

        // 기본 카테고리 저장
        List<Category> categories = new ArrayList<>();
        for (int i = 0; i < DEFAULT_CATEGORIES.size(); i++) {
            String name = DEFAULT_CATEGORIES.get(i);
            boolean isOperatorOnly = name.equals("공지"); // 공지만 true

            categories.add(Category.builder()
                    .caName(name)
                    .sortOrder(i)
                    .operatorOnly(isOperatorOnly) // ← 여기서 자동 true 설정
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

    @Override
    public List<CommunityDTO> findCreateCommunity(String uId) {
        return communityUserRepository.findCommunityByCreator(uId).stream().map(community -> {
            CommunityDTO dto = modelMapper.map(community, CommunityDTO.class);
            dto.setCId(community.getCId());
            dto.setName(community.getName());
            dto.setUrl(community.getUrl());
            dto.setGame(community.getGame());
            dto.setCreator(community.getCreator());
            dto.setDiscordLinked(community.isDiscordLinked());
            dto.setInviteUrl(community.getInviteUrl());
            dto.setPosts(postRepository.findPostCountFromCommunity(community.getCId()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<CommunityDTO> findFavoritesCommunity(String uId) {
        return favoriteRepository.findCommunitiesByUId(uId).stream().map(community -> {
            CommunityDTO dto = modelMapper.map(community, CommunityDTO.class);
            dto.setCId(community.getCId());
            dto.setName(community.getName());
            dto.setUrl(community.getUrl());
            dto.setGame(community.getGame());
            dto.setCreator(community.getCreator());
            dto.setDiscordLinked(community.isDiscordLinked());
            dto.setInviteUrl(community.getInviteUrl());
            dto.setPosts(postRepository.findPostCountFromCommunity(community.getCId()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<CommunityDTO> findSearchCommunity(String query){
        return communityRepository.findCommunitiesBySearch(query).stream().map(community -> {
            CommunityDTO dto = modelMapper.map(community, CommunityDTO.class);
            dto.setCId(community.getCId());
            dto.setAppid(community.getGame().getAppid());
            dto.setName(community.getName());
            dto.setGameName(community.getGame().getName());
            dto.setCreatorName(community.getCreator().getUName());
            dto.setUrl(community.getUrl());
            dto.setGameName(community.getGame().getName());
            dto.setCreatorName(community.getCreator().getUName());
            dto.setDiscordLinked(community.isDiscordLinked());
            dto.setInviteUrl(community.getInviteUrl());
            dto.setPosts(postRepository.findPostCountFromCommunity(community.getCId()));
            dto.setRegDate(community.getRegDate());
            dto.setTimeAgo(TimeService.calculateTimeAgo(community.getRegDate()));
            return dto;
        }).collect(Collectors.toList());
    }
}
