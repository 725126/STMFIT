package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommunityUserDTO {
    private Long cuId;
    private String userId;
    private String nickname;
    private String email;
    private String profileUrl;
    private String regDate; // 등록일자
    private boolean blocked; // 차단 여부
}
