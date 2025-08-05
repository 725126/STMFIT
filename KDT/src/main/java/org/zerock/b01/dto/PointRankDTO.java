package org.zerock.b01.dto;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PointRankDTO {

    private Long prId;
    private Long rankPoint;
    private String userName;
    private Boolean odd;
}
