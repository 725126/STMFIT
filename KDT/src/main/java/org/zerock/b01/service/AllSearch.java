package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.zerock.b01.dto.*;
import org.zerock.b01.dto.allDTO.*;

import java.time.LocalDate;
import java.util.Set;

public interface AllSearch {
    Page<GameDTO> gameSearchWithAll(String[] types, String keyword, String appId, String name, String thumbnailUrl, String gameUrl,
                                    String demo, String rating, String reviewScore, String reviewCount, String price,
                                    String originalPrice, String discount, String releaseDate, String modDate, String regDate,
                                    String developer, boolean communityCheck, boolean koreanSupport, Set<String> tags, String sort, String status, Pageable pageable);

    Page<PostDTO> myPageSearchWithAll(String[] types, String keyword, String myPageListType, String uId, Pageable pageable);
    Page<CommentDTO> commentSearchWithAll(String[] types, String keyword, String myPageListType, String uId, Pageable pageable);
}
