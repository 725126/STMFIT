package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.PostReport;
import org.zerock.b01.domain.UserBy;

public interface PostReportRepository extends JpaRepository<PostReport, Long> {
    // 중복 신고 방지용
    boolean existsByPostAndReporter(Post post, UserBy reporter);
}
