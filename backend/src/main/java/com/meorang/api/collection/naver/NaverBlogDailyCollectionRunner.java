package com.meorang.api.collection.naver;

import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.service.CollectionResult;
import java.time.LocalDate;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(100)
@ConditionalOnProperty(
    name = "app.collection.naver-blog.collect-on-startup",
    havingValue = "true"
)
public class NaverBlogDailyCollectionRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(
        NaverBlogDailyCollectionRunner.class
    );
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final NaverBlogDailyCollectionService collectionService;

    public NaverBlogDailyCollectionRunner(NaverBlogDailyCollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            CollectionResult result = collectionService.collect(LocalDate.now(SEOUL));
            logResult(result);
        } catch (RuntimeException exception) {
            log.warn("네이버 블로그 일간 수집 실패: {}", safeMessage(exception));
        }
    }

    private void logResult(CollectionResult result) {
        if (result.status() == CollectionRunStatus.COMPLETED) {
            log.info(
                "네이버 블로그 일간 수집 완료: runId={}, reused={}, fetched={}, inserted={}",
                result.runId(),
                result.reused(),
                result.fetchedCount(),
                result.insertedCount()
            );
            return;
        }
        log.warn(
            "네이버 블로그 기존 수집 실행 재사용: runId={}, status={}, reused={}",
            result.runId(),
            result.status(),
            result.reused()
        );
    }

    private String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "원인을 공개할 수 없는 오류" : message;
    }
}
