package org.zerock.b01.service;

import org.zerock.b01.dto.PostDTO;

public interface PostService {
    Long create(PostDTO postDTO, String writerId);

    String deletePost(Long pid, String currentUid);
}
