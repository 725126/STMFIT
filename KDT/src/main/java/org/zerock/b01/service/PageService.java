package org.zerock.b01.service;

import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.dto.PostDTO;

public interface PageService {
    PageResponseDTO<GameDTO> gameListWithAll(PageRequestDTO pageRequestDTO);
    PageResponseDTO<PostDTO> myPageWithAll(PageRequestDTO pageRequestDTO);
}
