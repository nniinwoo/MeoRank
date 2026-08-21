package com.meorang.api.ranking.dto;

import java.time.LocalDate;
import java.util.List;

public record RankingResponse(
    String period,
    LocalDate snapshotDate,
    boolean isDemo,
    List<HairRankingResponse> rankings
) {
}

