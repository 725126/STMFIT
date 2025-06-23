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
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(mappedBy = "favorites")
    private Set<Community> communities = new HashSet<>();

    @ManyToMany(mappedBy = "favorites")
    private Set<UserBy> userBy = new HashSet<>();
}
