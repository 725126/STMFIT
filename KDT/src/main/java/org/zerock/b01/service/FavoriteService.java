package org.zerock.b01.service;

import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;

public interface FavoriteService {
    PageResponseDTO<CommunityUserDTO> getFavoritesPaged(Long cid, PageRequestDTO pageRequestDTO);
}
