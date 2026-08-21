package com.meorang.api.collection.dto;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.domain.Observation;
import com.meorang.api.collection.domain.ObservationSentiment;
import java.time.OffsetDateTime;
import java.util.List;

public record CollectionInspectionResponse(
    String sourceKey,
    String sourceName,
    long totalObservationCount,
    RunSummary latestRun,
    List<ObservationSummary> observations
) {

    public record RunSummary(
        Long runId,
        String runKey,
        CollectionRunStatus status,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd,
        int fetchedCount,
        int insertedCount,
        int duplicateCount,
        OffsetDateTime startedAt,
        OffsetDateTime finishedAt
    ) {

        public static RunSummary from(CollectionRun run) {
            return new RunSummary(
                run.getId(),
                run.getRunKey(),
                run.getStatus(),
                run.getWindowStart(),
                run.getWindowEnd(),
                run.getFetchedCount(),
                run.getInsertedCount(),
                run.getDuplicateCount(),
                run.getStartedAt(),
                run.getFinishedAt()
            );
        }
    }

    public record ObservationSummary(
        Long id,
        String styleSlug,
        String styleName,
        OffsetDateTime observedAt,
        String contentText,
        String sourceUrl,
        int engagementCount,
        ObservationSentiment sentiment,
        OffsetDateTime createdAt
    ) {

        public static ObservationSummary from(Observation observation) {
            return new ObservationSummary(
                observation.getId(),
                observation.getHairStyle().getSlug(),
                observation.getHairStyle().getName(),
                observation.getObservedAt(),
                observation.getContentText(),
                observation.getSourceUrl(),
                observation.getEngagementCount(),
                observation.getSentiment(),
                observation.getCreatedAt()
            );
        }
    }
}
