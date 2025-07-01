package org.zerock.b01.service;

import org.zerock.b01.dto.PostDTO;

public interface PostService {
    void create(PostDTO postDTO, String writerId);
}
