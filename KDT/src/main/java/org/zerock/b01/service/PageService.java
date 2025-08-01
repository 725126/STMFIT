package org.zerock.b01.service;

import org.zerock.b01.dto.*;

public interface PageService {
    PageResponseDTO<GameDTO> gameListWithAll(PageRequestDTO pageRequestDTO);
    PageResponseDTO<PostDTO> myPageWithAll(PageRequestDTO pageRequestDTO);
    PageResponseDTO<CommentDTO> myPageCommentWithAll(PageRequestDTO pageRequestDTO);
}
