package com.meorang.api.collection.naver;

import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.ranking.service.DailyRankingGenerationResult;
import com.meorang.api.ranking.service.SearchTrendRankingGenerationService;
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
@Order(110)
@ConditionalOnProperty(
    name = "app.collection.naver-keyword-analysis.collect-on-startup",
    havingValue = "true"
)
public class NaverKeywordAnalysisRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(
        NaverKeywordAnalysisRunner.class
    );
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final NaverKeywordBlogCollectionService blogCollectionService;
    private final NaverSearchTrendCollectionService trendCollectionService;
    private final SearchTrendRankingGenerationService rankingGenerationService;

    public NaverKeywordAnalysisRunner(
        NaverKeywordBlogCollectionService blogCollectionService,
        NaverSearchTrendCollectionService trendCollectionService,
        SearchTrendRankingGenerationService rankingGenerationService
    ) {
        this.blogCollectionService = blogCollectionService;
        this.trendCollectionService = trendCollectionService;
        this.rankingGenerationService = rankingGenerationService;
    }

    @Override
    public void run(ApplicationArguments args) {
        LocalDate endDate = LocalDate.now(SEOUL).minusDays(1);
        LocalDate currentMonthStart = endDate.withDayOfMonth(1);
        LocalDate comparisonStart = currentMonthStart.minusMonths(1);

        collectBlog(currentMonthStart, endDate);
        if (collectTrend(comparisonStart, endDate)) {
            generateRanking(endDate);
        }
    }

    private void collectBlog(LocalDate startDate, LocalDate endDate) {
        try {
            CollectionResult result = blogCollectionService.collect(startDate, endDate);
            logResult("keyword-blog", result);
        } catch (RuntimeException exception) {
            log.warn("Naver keyword-blog collection failed: {}", safeMessage(exception));
        }
    }

    private boolean collectTrend(LocalDate startDate, LocalDate endDate) {
        try {
            CollectionResult result = trendCollectionService.collect(startDate, endDate);
            logResult("search-trend", result);
            return result.status() == CollectionRunStatus.COMPLETED;
        } catch (RuntimeException exception) {
            log.warn("Naver search-trend collection failed: {}", safeMessage(exception));
            return false;
        }
    }

    private void generateRanking(LocalDate snapshotDate) {
        try {
            DailyRankingGenerationResult result = rankingGenerationService.generate(
                snapshotDate
            );
            log.info(
                "Search-trend daily ranking generated: date={}, styles={}, version={}",
                result.snapshotDate(),
                result.rankingCount(),
                SearchTrendRankingGenerationService.SCORING_VERSION
            );
        } catch (RuntimeException exception) {
            log.warn("Search-trend daily ranking generation failed: {}", safeMessage(exception));
        }
    }

    private void logResult(String label, CollectionResult result) {
        if (result.status() == CollectionRunStatus.COMPLETED) {
            log.info(
                "Naver collection completed: type={}, runId={}, reused={}, fetched={}, inserted={}, duplicates={}",
                label,
                result.runId(),
                result.reused(),
                result.fetchedCount(),
                result.insertedCount(),
                result.duplicateCount()
            );
            return;
        }
        log.warn(
            "Naver collection run reused: type={}, runId={}, status={}, reused={}",
            label,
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
