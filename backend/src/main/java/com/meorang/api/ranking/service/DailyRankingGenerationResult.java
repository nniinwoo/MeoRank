package com.meorang.api.ranking.service;

import java.time.LocalDate;

public record DailyRankingGenerationResult(LocalDate snapshotDate, int rankingCount) {
}
