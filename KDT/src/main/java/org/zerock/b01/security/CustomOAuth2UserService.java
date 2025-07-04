package org.zerock.b01.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.MemberRole;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.UserByRepository;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserByRepository userByRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException{
        log.info("userRequest.......");
        log.info(userRequest);

        log.info("oauth2 user..........................");
        //클라이언트 이름 구하기
        ClientRegistration clientRegistration = userRequest.getClientRegistration();
        log.info(clientRegistration.getClientName());
        String clientName = clientRegistration.getClientName();

        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> paramMap = oAuth2User.getAttributes();
        log.info("@@param@@ : " + paramMap);

        String email = null;
        String memberName = "";
        String userType = "";
        String profileUrl = "";

        //여기서 정보 가져오기
        switch (clientName){
            case "kakao":
                email = getKakao(paramMap)[0];
                memberName = getKakao(paramMap)[1];
                profileUrl = getKakao(paramMap)[2];
                userType = "kakao";
                break;
            case "google":
                email = getGoogle(paramMap)[0];
                memberName = getGoogle(paramMap)[1];
                profileUrl = getGoogle(paramMap)[2];
                userType = "google";
                break;
        }

        return generateDTO(email, paramMap, memberName, profileUrl, userType);
    }

    //회원추가도 DTO 객체랑 맞춰야됨 싀....
    private UserBySecurityDTO generateDTO(String email, Map<String, Object> params, String memberName, String profileUrl, String userType){
        Optional<UserBy> result = userByRepository.findByUEmail(email);

        //데이터베이스에 해당 이메일 사용자가 없다면
        if(result.isEmpty()){
            //회원 추가 -- all_id는 이메일 주소? / 패스워드는 1111
            UserBy userBy = UserBy.builder()
                    .uId(email)
                    .uName(memberName) //나중에 카카오에게 받은 이름
                    .uPw(passwordEncoder.encode("1111"))
                    .uEmail(email)
                    .url(profileUrl)
                    .url2("none")
                    .userType(userType) //나중에 회원전환 시 변경
                    .build();

            userBy.addRole(MemberRole.USER);
             userByRepository.save(userBy);

            //UserBySecurityDTO 구성 및 반환
            UserBySecurityDTO userBySecurityDTO =
                    new UserBySecurityDTO(email, "1111", memberName, email,
                            profileUrl, "none", userType,
                            Arrays.asList(new SimpleGrantedAuthority("ROLE_USER")));
            userBySecurityDTO.setProps(params);

            return userBySecurityDTO;

        } else {
            UserBy userBy = result.get();
            UserBySecurityDTO userBySecurityDTO =
                    new UserBySecurityDTO(
                            userBy.getUId(),
                            userBy.getUPw(),
                            userBy.getUName(),
                            userBy.getUEmail(),
                            userBy.getUrl(),
                            userBy.getUrl2(),
                            userBy.getUserType(),
                            userBy.getRoleSet()
                                    .stream().map(memberRole ->
                                            new SimpleGrantedAuthority("ROLE_"+memberRole.name()))
                                    .collect(Collectors.toList())
                    );
            return userBySecurityDTO;
        }
    }

    //paramMap은 Oth2에서 사용하는 키-값 쌍의 형식 데이터 구조
    //기업마다 데이터구조가 다름
    private String[] getKakao(Map<String, Object> paramMap) {
        log.info("KAKAO-------------------------------");

        Object value = paramMap.get("kakao_account");
        log.info(value);

        LinkedHashMap accountMap = (LinkedHashMap) value;
        String[] kakaoData = new String[3]; // 배열 크기 3으로 변경
        kakaoData[0] = (String) accountMap.get("email");

        Map<String, Object> profile = (Map<String, Object>) accountMap.get("profile");
        kakaoData[1] = (String) profile.get("nickname");
        kakaoData[2] = (String) profile.get("profile_image_url"); // 프로필 사진 URL 추가

        log.info("Email: " + kakaoData[0] + "  Name: " + kakaoData[1] + "  Picture: " + kakaoData[2]);
        return kakaoData;
    }

    private String[] getGoogle(Map<String, Object> paramMap) {
        log.info("GOOGLE-------------------------------");
        String[] googleData = new String[4];
        googleData[0] = (String) paramMap.get("email");
        googleData[1] = (String) paramMap.get("name");
        googleData[2] = (String) paramMap.get("picture");
        googleData[3] = (String) paramMap.get("locale");
        log.info("Email: " + googleData[0] + "Name: " + googleData[1] + "Picture: " + googleData[2] + "Locale: " + googleData[3]);
        return googleData;
    }
}
