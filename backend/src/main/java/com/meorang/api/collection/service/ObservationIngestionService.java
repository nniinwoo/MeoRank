package com.meorang.api.collection.service;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.collection.collector.ObservationCollector;
import com.meorang.api.common.error.BadRequestException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ObservationIngestionService {

    private static final int SOURCE_KEY_MAX_LENGTH = 80;
    private static final int RUN_KEY_MAX_LENGTH = 120;
    private static final String COLLECTOR_ERROR =
        "COLLECTOR_ERROR: 수집기 실행 중 오류가 발생했습니다.";
    private static final String PERSISTENCE_ERROR =
        "PERSISTENCE_ERROR: 관측 데이터 저장 중 오류가 발생했습니다.";

    private final CollectionRunLifecycleService lifecycleService;
    private final ObservationPersistenceService persistenceService;

    public ObservationIngestionService(
        CollectionRunLifecycleService lifecycleService,
        ObservationPersistenceService persistenceService
    ) {
        this.lifecycleService = lifecycleService;
        this.persistenceService = persistenceService;
    }

    public CollectionResult ingest(
        String sourceKey,
        String runKey,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd,
        ObservationCollector collector
    ) {
        CollectionRequest request = validateRequest(
            sourceKey, runKey, windowStart, windowEnd, collector
        );
        String normalizedSourceKey = sourceKey.strip();
        String normalizedRunKey = runKey.strip();

        CollectionResult existing = lifecycleService.find(normalizedSourceKey, normalizedRunKey)
            .orElse(null);
        if (existing != null) {
            return existing;
        }

        CollectionResult started;
        try {
            started = lifecycleService.start(
                normalizedSourceKey,
                normalizedRunKey,
                request.windowStart(),
                request.windowEnd()
            );
        } catch (DataIntegrityViolationException exception) {
            return lifecycleService.find(normalizedSourceKey, normalizedRunKey)
                .orElseThrow(() -> new CollectionIngestionException(
                    "동일한 수집 실행이 처리 중입니다."
                ));
        }

        List<CollectedObservation> collected;
        try {
            collected = collector.collect(request);
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(started.runId(), 0, COLLECTOR_ERROR);
            throw new CollectionIngestionException("수집기 실행에 실패했습니다.");
        }

        int fetchedCount = collected == null ? 0 : collected.size();
        try {
            return persistenceService.persist(started.runId(), request, collected);
        } catch (DataIntegrityViolationException exception) {
            return retryAfterConcurrentDuplicate(
                started.runId(), request, collected, fetchedCount
            );
        } catch (CollectionIngestionException exception) {
            markValidationFailure(started.runId(), fetchedCount, exception);
            throw exception;
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(started.runId(), fetchedCount, PERSISTENCE_ERROR);
            throw new CollectionIngestionException("관측 데이터 저장에 실패했습니다.");
        }
    }

    private CollectionResult retryAfterConcurrentDuplicate(
        Long runId,
        CollectionRequest request,
        List<CollectedObservation> collected,
        int fetchedCount
    ) {
        try {
            return persistenceService.persist(runId, request, collected);
        } catch (CollectionIngestionException exception) {
            markValidationFailure(runId, fetchedCount, exception);
            throw exception;
        } catch (RuntimeException exception) {
            lifecycleService.markFailed(runId, fetchedCount, PERSISTENCE_ERROR);
            throw new CollectionIngestionException("관측 데이터 저장에 실패했습니다.");
        }
    }

    private void markValidationFailure(
        Long runId,
        int fetchedCount,
        CollectionIngestionException exception
    ) {
        lifecycleService.markFailed(
            runId,
            fetchedCount,
            "VALIDATION_ERROR: " + exception.getMessage()
        );
    }

    private CollectionRequest validateRequest(
        String sourceKey,
        String runKey,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd,
        ObservationCollector collector
    ) {
        if (sourceKey == null || sourceKey.isBlank()) {
            throw new BadRequestException("데이터 출처 키는 필수입니다.");
        }
        if (sourceKey.strip().length() > SOURCE_KEY_MAX_LENGTH) {
            throw new BadRequestException("데이터 출처 키가 허용 길이를 초과했습니다.");
        }
        if (runKey == null || runKey.isBlank()) {
            throw new BadRequestException("수집 실행 키는 필수입니다.");
        }
        if (runKey.strip().length() > RUN_KEY_MAX_LENGTH) {
            throw new BadRequestException("수집 실행 키가 허용 길이를 초과했습니다.");
        }
        if (collector == null) {
            throw new BadRequestException("수집기는 필수입니다.");
        }

        try {
            return new CollectionRequest(windowStart, windowEnd);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("수집 시작 시각은 종료 시각보다 빨라야 합니다.");
        }
    }
}
