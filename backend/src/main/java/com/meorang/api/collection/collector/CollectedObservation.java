package com.meorang.api.collection.collector;

import com.meorang.api.collection.domain.ObservationSentiment;
import java.time.OffsetDateTime;

public record CollectedObservation(
    String externalId,
    String hairStyleSlug,
    OffsetDateTime observedAt,
    String contentText,
    int engagementCount,
    ObservationSentiment sentiment,
    String sourceUrl
) {
    public CollectedObservation(
        String externalId,
        String hairStyleSlug,
        OffsetDateTime observedAt,
        String contentText,
        int engagementCount,
        ObservationSentiment sentiment
    ) {
        this(externalId, hairStyleSlug, observedAt, contentText,
            engagementCount, sentiment, null);
    }
}
