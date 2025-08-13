package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.zerock.b01.dto.*;

public interface PageService {
    PageResponseDTO<GameDTO> gameListWithAll(PageRequestDTO pageRequestDTO);
    PageResponseDTO<PostDTO> myPageWithAll(PageRequestDTO pageRequestDTO);
    PageResponseDTO<CommentDTO> myPageCommentWithAll(PageRequestDTO pageRequestDTO);
    //Page<CommunityBlockDTO> getCommunityBlockList(int page, int size);
    Page<CommunityDTO> getCommunityList(int page, int size);
    Page<UserByDTO> getUserList(int page, int size);
}
