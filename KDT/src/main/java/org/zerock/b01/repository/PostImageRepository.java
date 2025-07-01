package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.PostImage;

public interface PostImageRepository extends JpaRepository<PostImage, Long> {
}
