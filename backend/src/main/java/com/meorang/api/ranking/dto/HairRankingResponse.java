package com.meorang.api.ranking.dto;

import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.style.domain.HairStyle;
import java.math.BigDecimal;
import java.util.List;

public record HairRankingResponse(
    Long styleId,
    String slug,
    String name,
    String category,
    String lengthType,
    String description,
    String maintenanceLevel,
    int rank,
    BigDecimal score,
    int rankChange,
    Integer mentionCount,
    BigDecimal positiveRatio,
    BigDecimal trendInterest,
    BigDecimal trendGrowthRate,
    String tone,
    List<String> tags
) {
    public static HairRankingResponse from(RankingSnapshot snapshot) {
        HairStyle style = snapshot.getHairStyle();
        boolean trendRanking = "DAILY_V2".equals(snapshot.getScoringVersion());
        return new HairRankingResponse(
            style.getId(),
            style.getSlug(),
            style.getName(),
            style.getCategory(),
            style.getLengthType(),
            style.getDescription(),
            style.getMaintenanceLevel(),
            snapshot.getRank(),
            snapshot.getScore(),
            snapshot.getRankChange(),
            trendRanking ? null : snapshot.getMentionCount(),
            trendRanking ? null : snapshot.getPositiveRatio(),
            snapshot.getTrendInterest(),
            snapshot.getTrendGrowthRate(),
            style.getTone(),
            style.getTags()
        );
    }
}

