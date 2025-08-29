package org.zerock.b01.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zerock.b01.repository.CategoryRepository;
import org.zerock.b01.repository.PostRepository;

import java.time.LocalDateTime;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class PurgeSchedulerService {
    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;

    // 10분마다 게시글 정리
    @Transactional
    @Scheduled(cron = "0 */10 * * * *", zone = "Asia/Seoul")
    public void purgePosts() {
        log.info("[purgePosts] tick: {}", LocalDateTime.now());
        final int CHUNK = 500;
        while (true) {
            List<Long> ids = postRepository.findDeletablePostIds(LocalDateTime.now(),
                    PageRequest.of(0, CHUNK));
            if (ids.isEmpty()) break;

            // 의존 데이터 순차 삭제
            postRepository.deleteCommentRecommendsByPostIds(ids);
            postRepository.deleteCommentsByPostIds(ids);
            postRepository.deleteLikesByPostIds(ids);
            postRepository.deleteReportsByPostIds(ids);
            postRepository.deleteImagesByPostIds(ids);
            postRepository.deletePostsByIds(ids);
        }
    }

    // 새벽 3시마다 카테고리 정리(게시글이 비었는지만 확인)
    @Transactional
    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Seoul")
    public void purgeCategories() {
        final int CHUNK = 200;
        log.info("[purgeCategories] tick: {}", LocalDateTime.now());
        while (true) {
            List<Long> caIds = categoryRepository.findDeletableCategoryIds(LocalDateTime.now(),
                    PageRequest.of(0, CHUNK));
            if (caIds.isEmpty()) break;

            // 남은 게시글 없는 것만 필터
            List<Long> deletable = caIds.stream()
                    .filter(id -> categoryRepository.countPostsInCategory(id) == 0)
                    .toList();

            if (!deletable.isEmpty()) {
                categoryRepository.deleteCategoriesByIds(deletable);
            }

            // 만약 어떤 카테고리에 아직 소프트 삭제 상태 글이 남아있다면,
            // 다음 배치 사이클에서 게시글이 먼저 정리되고 카테고리는 그 다음에 떨어져 나감.
        }
    }

    // 카테고리/게시글 복원
    @Transactional
    @Scheduled(cron = "0 */5 * * * *", zone = "Asia/Seoul") // 5분마다 확인
    public void restoreCategoriesAndPosts() {
        log.info("[restoreCategoriesAndPosts] tick: {}", LocalDateTime.now());

        final int CHUNK = 200;
        while (true) {
            List<Long> caIds = categoryRepository.findRestorableCategoryIds(LocalDateTime.now(),
                    PageRequest.of(0, CHUNK));
            if (caIds.isEmpty()) break;

            // 카테고리 복원
            categoryRepository.restoreCategoriesByIds(caIds);

            // 해당 카테고리 속 게시글 복원
            postRepository.restorePostsByCategoryIds(caIds);
        }
    }

}
