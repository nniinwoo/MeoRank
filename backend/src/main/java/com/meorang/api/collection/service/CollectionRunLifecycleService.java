package com.meorang.api.collection.service;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.repository.DataSourceRepository;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.common.error.NotFoundException;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollectionRunLifecycleService {

    private final DataSourceRepository dataSourceRepository;
    private final CollectionRunRepository collectionRunRepository;

    public CollectionRunLifecycleService(
        DataSourceRepository dataSourceRepository,
        CollectionRunRepository collectionRunRepository
    ) {
        this.dataSourceRepository = dataSourceRepository;
        this.collectionRunRepository = collectionRunRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<CollectionResult> find(String sourceKey, String runKey) {
        return collectionRunRepository.findByDataSourceSourceKeyAndRunKey(sourceKey, runKey)
            .map(run -> CollectionResult.from(run, true));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CollectionResult start(
        String sourceKey,
        String runKey,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd
    ) {
        DataSource dataSource = dataSourceRepository.findBySourceKey(sourceKey)
            .orElseThrow(() -> new NotFoundException("데이터 출처를 찾을 수 없습니다."));
        if (!dataSource.isEnabled()) {
            throw new BadRequestException("비활성화된 데이터 출처입니다.");
        }

        CollectionRun run = collectionRunRepository.saveAndFlush(
            new CollectionRun(dataSource, runKey, windowStart, windowEnd)
        );
        return CollectionResult.from(run, false);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long runId, int fetchedCount, String safeErrorMessage) {
        CollectionRun run = collectionRunRepository.findById(runId)
            .orElseThrow(() -> new IllegalStateException("수집 실행 이력을 찾을 수 없습니다."));
        run.fail(fetchedCount, safeErrorMessage);
    }
}
