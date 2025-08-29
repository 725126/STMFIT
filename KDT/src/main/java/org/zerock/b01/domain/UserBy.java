package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.*;
import org.zerock.b01.service.TimeService;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBy extends BaseEntity {

    @Id
    private String uId;

    private String uPw;
    private String uName;
    private String uEmail;
    private String userType;

    private String birthday;
    private String uPhone;
    private String gender;

    private String url; // 프로필사진
    private String url2;

    private long actScore;

    private boolean block;
    private LocalDateTime blockDate;
    private LocalDateTime blockUntil;

    @Builder.Default
    private long totalReports = 0; // 누적 신고 수
    @Builder.Default
    private long approvedReports = 0; // 승인된 신고 수

    @ElementCollection(fetch = FetchType.LAZY)
    @Builder.Default
    @org.hibernate.annotations.Cascade(org.hibernate.annotations.CascadeType.ALL)
    @Enumerated(EnumType.ORDINAL)
    private Set<MemberRole> roleSet = new HashSet<>();

    public void addRole(MemberRole role) {
       this.roleSet.add(role);
    }
    public void clearRoles() {
        this.roleSet.clear();
    }
    public void calculate(String type, long point, String gameCalculate) {
        this.actScore = TimeService.calculateScore(this.actScore, point, type, gameCalculate);
    }

    public void setBlock(boolean blocked, int days) {
        this.block = !blocked;
        if (!blocked) {
            this.blockDate = LocalDateTime.now();
            this.blockUntil = blockDate.plusDays(days);
        } else {
            this.blockDate = null;
            this.blockUntil = null;
        }
    }

    public void setFixUser(String uName, String birthday, String gender) {
        this.uName = uName;
        this.birthday = birthday;
        this.gender = gender;
    }

    public void incrementTotalReports() {
        this.totalReports++;
    }

    public void decrementTotalReports() {
        if (this.totalReports > 0) this.totalReports--;
    }

    public void incrementApprovedReports() {
        this.approvedReports++;
    }

    public void decrementApprovedReports() {
        if (this.approvedReports > 0) this.approvedReports--;
    }
}