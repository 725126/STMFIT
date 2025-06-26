package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Community;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByCommunityOrderBySortOrderAsc(Community community);
    List<Category> findByCommunity(Community community);
}
