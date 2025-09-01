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
import org.zerock.b01.domain.PointRank;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.PointRankRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.security.UserBySecurityDTO;
import org.zerock.b01.service.TimeService;
import org.zerock.b01.service.UserByService;

import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class UserByServiceImpl implements UserByService {

    private final UserByRepository userByRepository;
    private final ModelMapper modelMapper;
    private final PostRepository postRepository;

    public UserByDTO findUserByDTO(String uId){
        log.info("들어온: " + uId);
        Optional<UserBy> userBy = userByRepository.findByUId(uId);
        log.info("최종123" + userBy.get().getUId());
        return modelMapper.map(userBy, UserByDTO.class);
    }

    public UserByDTO findUserByPid(Long pid){
        UserBy user = postRepository.findPost(pid).orElseThrow(() -> new UsernameNotFoundException("Post not found"));
        return modelMapper.map(user, UserByDTO.class);
    }
}
