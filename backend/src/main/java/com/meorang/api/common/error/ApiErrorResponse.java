package com.meorang.api.common.error;

import java.time.OffsetDateTime;

public record ApiErrorResponse(
    String code,
    String message,
    OffsetDateTime timestamp
) {
}

