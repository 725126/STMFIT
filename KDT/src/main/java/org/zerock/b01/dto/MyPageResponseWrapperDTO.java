package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Game;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyPageResponseWrapperDTO {
    private PageResponseDTO<PostDTO> pageResponse;
    private PageResponseDTO<CommentDTO> pageResponseComment;
    private List<Map<String, String>> dataList;
    private Map<Long, Game> postGameMap;
}
