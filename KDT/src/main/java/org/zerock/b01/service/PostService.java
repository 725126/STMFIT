package org.zerock.b01.service;

import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.dto.PostReadDTO;

import java.util.List;

public interface PostService {
    Long create(PostDTO postDTO, String writerId);

    void update(Long pid, PostDTO dto, String writerId);

    String deletePost(Long pid, String currentUid);

    PageResponseDTO<PostDTO> getPagedPosts(Long cid, PageRequestDTO pageRequestDTO);

    List<PostDTO> getPostByUId(String uId);

    PostReadDTO getReadDto(Long pid, String currentUserId);

    PostReadDTO getReadDtoWithViewCount(Long pid, String currentUserId);
}
