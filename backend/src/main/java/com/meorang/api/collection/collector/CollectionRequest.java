package com.meorang.api.collection.collector;

import java.time.OffsetDateTime;

public record CollectionRequest(OffsetDateTime windowStart, OffsetDateTime windowEnd) {

    public CollectionRequest {
        if (windowStart == null || windowEnd == null || !windowStart.isBefore(windowEnd)) {
            throw new IllegalArgumentException("수집 시작 시각은 종료 시각보다 빨라야 합니다.");
        }
    }
}
