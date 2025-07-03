package org.zerock.b01.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Favorite;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.FavoriteRepository;
import org.zerock.b01.repository.UserByRepository;

import java.security.Principal;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/favorite")
public class FavoriteAPIController {
    private final FavoriteRepository favoriteRepository;
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;

    @PostMapping("/{communityId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long communityId,
                                         Principal principal) {

        UserBy user = userByRepository.findById(principal.getName())
                .orElseThrow(() -> new RuntimeException("유저 없음"));

        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new RuntimeException("커뮤니티 없음"));

        if (favoriteRepository.existsByUserAndCommunity(user, community)) {
            return ResponseEntity.badRequest().body("이미 즐겨찾기한 커뮤니티입니다.");
        }

        Favorite favorite = Favorite.builder()
                .user(user)
                .community(community)
                .build();

        community.addFavorite();
        favoriteRepository.save(favorite);

        return ResponseEntity.ok("즐겨찾기 완료");
    }

    @DeleteMapping("/{communityId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long communityId,
                                            Principal principal) {

        UserBy user = userByRepository.findById(principal.getName())
                .orElseThrow(() -> new RuntimeException("유저 없음"));

        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new RuntimeException("커뮤니티 없음"));

        Favorite favorite = favoriteRepository.findByUserAndCommunity(user, community)
                .orElseThrow(() -> new RuntimeException("즐겨찾기 내역 없음"));

        community.minusFavorite();
        favoriteRepository.delete(favorite);
        return ResponseEntity.ok("즐겨찾기 취소");
    }
}
