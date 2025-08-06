package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointRank extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prId;

    @Setter
    private Long rankPoint;
    @Setter
    private Boolean odd;

    @OneToOne
    @JoinColumn(name = "u_id")
    private UserBy userBy;
}
