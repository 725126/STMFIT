package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Tag;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, String> {
    @Query("select t from Tag t where t.tagId = :tagId")
    Optional<Tag> findByName(@Param("tagId") String tagId);
}
