package com.meorang.api.ranking.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record RankingResponse(
    String period,
    LocalDate snapshotDate,
    String scoringVersion,
    OffsetDateTime generatedAt,
    boolean isDemo,
    List<HairRankingResponse> rankings
) {
}

