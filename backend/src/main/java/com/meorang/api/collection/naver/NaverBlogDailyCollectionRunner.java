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
            log.warn("Naver daily blog collection failed: {}", safeMessage(exception));
        }
    }

    private void logResult(CollectionResult result) {
        if (result.status() == CollectionRunStatus.COMPLETED) {
            log.info(
                "Naver daily blog collection completed: runId={}, reused={}, fetched={}, inserted={}",
                result.runId(),
                result.reused(),
                result.fetchedCount(),
                result.insertedCount()
            );
            return;
        }
        log.warn(
            "Naver daily blog collection run reused: runId={}, status={}, reused={}",
            result.runId(),
            result.status(),
            result.reused()
        );
    }

    private String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()
            || message.chars().anyMatch(character -> character < 32 || character > 126)) {
            return exception.getClass().getSimpleName();
        }
        return message;
    }
}
