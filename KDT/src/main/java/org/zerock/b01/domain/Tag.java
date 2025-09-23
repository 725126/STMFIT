package org.zerock.b01.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tag {

    @Id
    @Column(length = 100)
    private String tagId; // 예: "RPG", "캐주얼", "2D"

    @OneToMany(mappedBy = "tag", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<GameTag> games = new HashSet<>();

    public Tag(String tagId) {
        this.tagId = tagId;
    }
}
