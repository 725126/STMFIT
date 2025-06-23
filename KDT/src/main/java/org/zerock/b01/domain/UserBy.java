package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.*;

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

    private String url;
    private String url2;

//    @ManyToMany(fetch = FetchType.LAZY)
//    @JoinTable(
//            name = "community_user_favorite",
//            joinColumns = @JoinColumn(name = "userby_u_id"),
//            inverseJoinColumns = @JoinColumn(name = "favorite_id")
//    )
//    private Set<Favorite> favorites = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @Builder.Default
    @org.hibernate.annotations.Cascade(org.hibernate.annotations.CascadeType.ALL)
    private Set<MemberRole> roleSet = new HashSet<>();

    public void addRole(MemberRole role) {
       this.roleSet.add(role);
    }
    public void clearRoles() {
        this.roleSet.clear();
    }
}