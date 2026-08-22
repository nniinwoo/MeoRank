package com.meorang.api.collection.keyword.trend;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CollectedSearchTrendPoint(
    String keywordGroupKey,
    LocalDate periodStart,
    TrendTimeUnit timeUnit,
    SearcherGender searcherGender,
    BigDecimal rawRatio,
    BigDecimal anchorRatio,
    BigDecimal normalizedRatio
) {
}
