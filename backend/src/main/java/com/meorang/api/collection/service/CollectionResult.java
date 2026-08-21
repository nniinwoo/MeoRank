package com.meorang.api.collection.service;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;

public record CollectionResult(
    Long runId,
    CollectionRunStatus status,
    boolean reused,
    int fetchedCount,
    int insertedCount,
    int duplicateCount
) {

    public static CollectionResult from(CollectionRun run, boolean reused) {
        return new CollectionResult(
            run.getId(),
            run.getStatus(),
            reused,
            run.getFetchedCount(),
            run.getInsertedCount(),
            run.getDuplicateCount()
        );
    }
}
