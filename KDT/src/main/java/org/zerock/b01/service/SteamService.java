package org.zerock.b01.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.zerock.b01.domain.MemberRole;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.dto.steamDTO.SteamApiResponseDTO;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.security.UserBySecurityDTO;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Service
public class SteamService {

    private final UserByRepository userByRepository;
    @Value("${steam.api-key}")
    private String apiKey;

    @Value("${my-domain}")
    private String myDomain;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ModelMapper modelMapper = new ModelMapper();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SteamService(UserByRepository userByRepository) {
        this.userByRepository = userByRepository;
    }

    public String generateSteamLoginUrl() {
        return "https://steamcommunity.com/openid/login"
                + "?openid.ns=http://specs.openid.net/auth/2.0"
                + "&openid.mode=checkid_setup"
                + "&openid.return_to=" + myDomain + "/homePage/login/steam/callback"
                + "&openid.realm=" + myDomain
                + "&openid.identity=http://specs.openid.net/auth/2.0/identifier_select"
                + "&openid.claimed_id=http://specs.openid.net/auth/2.0/identifier_select";
    }

    public UserBySecurityDTO getSteamUserProfile(String steamId) {
        String url = "https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v2/" +
                "?key=" + apiKey + "&steamids=" + steamId;

        String json = restTemplate.getForObject(url, String.class);

        Optional<UserBy> optionalUser = userByRepository.findByUId(steamId);
        UserBy user;

        try {
            SteamApiResponseDTO apiResponse = objectMapper.readValue(json, SteamApiResponseDTO.class);

            if (apiResponse.getResponse() != null && !apiResponse.getResponse().getPlayers().isEmpty()) {
                SteamApiResponseDTO.Player player = apiResponse.getResponse().getPlayers().get(0);

                if (optionalUser.isEmpty()) {
                    log.info("새 Steam 유저, DB에 등록: " + steamId);

                    user = UserBy.builder()
                            .uId(player.getSteamid())
                            .uName(player.getPersonaname())
                            .uPw(passwordEncoder.encode("1111"))
                            .url(player.getAvatarfull())
                            .url2(player.getProfileurl())
                            .userType("steam")
                            .roleSet(Set.of(MemberRole.USER))
                            .build();

                    userByRepository.save(user);
                } else {
                    user = optionalUser.get();
                }
            } else {
                throw new RuntimeException("Steam API 응답에 유저 정보가 없습니다.");
            }

            Collection<? extends GrantedAuthority> authorities = user.getRoleSet().stream()
                    .map(role -> (GrantedAuthority) () -> "ROLE_" + role.name())
                    .collect(Collectors.toSet());

            UserBySecurityDTO usDTO = new UserBySecurityDTO(
                    user.getUId(),
                    user.getUPw() == null ? "" : user.getUPw(),
                    user.getUName(),
                    user.getUEmail(),
                    user.getUrl(),
                    user.getUrl2(),
                    user.getUserType(),
                    authorities
            );

            log.info("필드 값123: url={}, url2={}, userType={}",
                    user == null ? "user==null" : user.getUrl(),
                    user == null ? "user==null" : user.getUrl2(),
                    user == null ? "user==null" : user.getUserType());

            return usDTO;

        } catch (Exception e) {
            throw new RuntimeException("Steam API JSON 파싱 실패", e);
        }
    }

    public String extractSteamIdFromClaimedId(String claimedId) {
        // 이런식으로 유저 id가 들어옴 "https://steamcommunity.com/openid/id/76561198006409530"
        if (claimedId != null && claimedId.startsWith("https://steamcommunity.com/openid/id/")) {
            return claimedId.substring(claimedId.lastIndexOf("/") + 1);
        }
        throw new IllegalArgumentException("Invalid claimed_id: " + claimedId);
    }

    public String getPlayerSummaries(String steamId) {
        String url = "https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v2/?" +
                "key=" + apiKey +
                "&steamids=" + steamId;

        return restTemplate.getForObject(url, String.class);
    }

    public String getOwnedGames(String steamId) {
        String url = "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/?" +
                "key=" + apiKey +
                "&steamid=" + steamId +
                "&include_appinfo=true" +
                "&include_played_free_games=true";

        return restTemplate.getForObject(url, String.class);
    }
}
