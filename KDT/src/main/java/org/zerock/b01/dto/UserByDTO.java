package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.MemberRole;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.service.TimeService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserByDTO {
    private String uId;
    private String uPw;
    private String uName;
    private String uEmail;
    private String userType;

    private String birthday;
    private String uPhone;
    private String gender;

    private String url;
    private String url2;

    private String role;
    private Set<MemberRole> roleSet;
    private LocalDateTime regDate;
    private LocalDateTime modDate;

    private long actScore;

    private String block;
    private LocalDateTime blockDate;

    public void steam(String steamid, String personaname, String avatarfull, String profileurl, String role, LocalDateTime regDate, LocalDateTime modDate) {
        this.uId = steamid;
        this.uName = personaname;
        this.url = avatarfull;
        this.url2 = profileurl;
    }

    public UserByDTO(UserBy userBy) {
        this.uId = userBy.getUId();
        this.uPw = userBy.getUPw();
        this.uName = userBy.getUName();
        this.uEmail = userBy.getUEmail();
        this.userType = userBy.getUserType();
        this.birthday = userBy.getBirthday();
        this.uPhone = userBy.getUPhone();
        this.gender = userBy.getGender();
        this.url = userBy.getUrl();
        this.url2 = userBy.getUrl2();
        this.role = userBy.getRoleSet().toString();
        this.roleSet = userBy.getRoleSet();
        this.regDate = userBy.getRegDate();
        this.modDate = userBy.getModDate();
        this.actScore = userBy.getActScore();
        this.block = userBy.getBlock();
        this.blockDate = userBy.getBlockDate();
    }

    public static UserByDTO fromEntity(UserBy userBy) {
        if (userBy == null) {
            return null;
        }

        return UserByDTO.builder()
                .uId(userBy.getUId())
                .uPw(userBy.getUPw())
                .uName(userBy.getUName())
                .uEmail(userBy.getUEmail())
                .userType(userBy.getUserType())
                .birthday(userBy.getBirthday())
                .uPhone(userBy.getUPhone())
                .gender(userBy.getGender())
                .url(userBy.getUrl())
                .url2(userBy.getUrl2())
                .role(userBy.getRoleSet().toString())
                .roleSet(userBy.getRoleSet())
                .regDate(userBy.getRegDate())
                .modDate(userBy.getModDate())
                .actScore(userBy.getActScore())
                .block(userBy.getBlock())
                .blockDate(userBy.getBlockDate())
                .build();
    }
}
