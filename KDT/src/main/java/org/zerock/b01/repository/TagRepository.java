package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Tag;

public interface TagRepository extends JpaRepository<Tag, String> {

}
