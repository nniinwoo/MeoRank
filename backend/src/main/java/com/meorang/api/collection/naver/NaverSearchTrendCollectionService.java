package com.meorang.api.collection.naver;

import com.meorang.api.collection.keyword.trend.CollectedSearchTrendPoint;
import com.meorang.api.collection.keyword.trend.SearchTrendPersistenceService;
import com.meorang.api.collection.service.CollectionIngestionException;
import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.collection.service.CollectionRunLifecycleService;
import com.meorang.api.common.error.BadRequestException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class NaverSearchTrendCollectionService {

    public static final String SOURCE_KEY = "naver-search-trend";
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final int MAX_RANGE_DAYS = 400;
    private static final String COLLECTOR_ERROR =
        "COLLECTOR_ERROR: 검색어 트렌드 수집 중 오류가 발생했습니다.";
    private static final String PERSISTENCE_ERROR =
        "PERSISTENCE_ERROR: 검색어 트렌드 저장 중 오류가 발생했습니다.";

    private final CollectionRunLifecycleService lifecycleService;
    private final NaverSearchTrendCollector collector;
    private final SearchTrendPersistenceService persistenceService;
    private final NaverKeywordAnalysisProperties properties;

    public NaverSearchTrendCollectionService(
        CollectionRunLifecycleService lifecycleService,
        NaverSearchTrendCollector collector,
        SearchTrendPersistenceService persistenceService,
        NaverKeywordAnalysisProperties properties
    ) {
        this.lifecycleService = lifecycleService;
        this.collector = collector;
        this.persistenceService = persistenceService;
        this.properties = properties;
    }

    public CollectionResult collect(LocalDate startDate, LocalDate endDate) {
        validateRange(startDate, endDate);
        String runKey = properties.resolveTrendRunKey(startDate, endDate);
        CollectionResult existing = lifecycleService.find(SOURCE_KEY, runKey).orElse(null);
        if (existing != null) {
            return existing;
        }

        CollectionResult started;
        try {
            started = lifecycleService.start(
                SOURCE_KEY,
                runKey,
                startDate.atStartOfDay(SEOUL).toOffsetDateTime(),
                endDate.plusDays(1).atStartOfDay(SEOUL).toOffsetDateTime()
            );
        } catch (DataIntegrityViolationException exception) {
            return lifecycleService.find(SOURCE_KEY, runKey)
                .orElseThrow(() -> new CollectionIngestionException(
                    "동일한 검색어 트렌드 수집이 처리 중입니다."
                ));
        }

        List<CollectedSearchTrendPoint> collected;
        try {
            collected = collector.collect(startDate, endDate);
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(started.runId(), 0, COLLECTOR_ERROR);
            throw new CollectionIngestionException("검색어 트렌드 수집에 실패했습니다.");
        }

        int fetchedCount = collected == null ? 0 : collected.size();
        try {
            return persistenceService.persist(started.runId(), startDate, endDate, collected);
        } catch (DataIntegrityViolationException exception) {
            return retryAfterDuplicate(started.runId(), startDate, endDate, collected,
                fetchedCount);
        } catch (CollectionIngestionException exception) {
            lifecycleService.markFailed(
                started.runId(), fetchedCount, "VALIDATION_ERROR: " + exception.getMessage()
            );
            throw exception;
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(started.runId(), fetchedCount, PERSISTENCE_ERROR);
            throw new CollectionIngestionException("검색어 트렌드 저장에 실패했습니다.");
        }
    }

    private CollectionResult retryAfterDuplicate(
        Long runId,
        LocalDate startDate,
        LocalDate endDate,
        List<CollectedSearchTrendPoint> collected,
        int fetchedCount
    ) {
        try {
            return persistenceService.persist(runId, startDate, endDate, collected);
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(runId, fetchedCount, PERSISTENCE_ERROR);
            throw new CollectionIngestionException("검색어 트렌드 저장에 실패했습니다.");
        }
    }

    private void validateRange(LocalDate startDate, LocalDate endDate) {
        properties.validate();
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new BadRequestException("트렌드 수집 시작일은 종료일보다 늦을 수 없습니다.");
        }
        if (endDate.isAfter(LocalDate.now(SEOUL))) {
            throw new BadRequestException("미래 날짜의 검색어 트렌드는 수집할 수 없습니다.");
        }
        long rangeDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (rangeDays > MAX_RANGE_DAYS) {
            throw new BadRequestException("검색어 트렌드 수집 기간은 400일 이하여야 합니다.");
        }
    }
}
