package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.MemberRole;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.UserByService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class UserByServiceImpl implements UserByService {

    private final UserByRepository userByRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public UserBySecurityDTO loadUserBySteamId(String steamId) {
        Optional<UserBy> optionalUser = userByRepository.findByUId(steamId);

        UserBy user;
        if (optionalUser.isEmpty()) {
            log.info("새 Steam 유저, DB에 등록: " + steamId);

            user = UserBy.builder()
                    .uId(steamId)
                    .uPw(passwordEncoder.encode("1111"))
                    .uName("SteamUser_" + steamId)  // 기본 이름 세팅, 나중에 프로필에서 업데이트 가능
                    .userType("steam")
                    .roleSet(Set.of(MemberRole.USER))
                    .build();

            userByRepository.save(user);
        } else {
            user = optionalUser.get();
        }

        Collection<? extends GrantedAuthority> authorities = user.getRoleSet().stream()
                .map(role -> (GrantedAuthority) () -> "ROLE_" + role.name())
                .collect(Collectors.toSet());

        return new UserBySecurityDTO(
                user.getUId(),
                user.getUPw() == null ? "" : user.getUPw(),
                user.getUName(),
                user.getUEmail(),
                user.getUrl(),
                user.getUserType(),
                authorities
        );
    }

    public UserByDTO findUserByDTO(String uId){
        Optional<UserBy> userBy = userByRepository.findByUId(uId);
        return modelMapper.map(userBy, UserByDTO.class);
    }
}
