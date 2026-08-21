package com.meorang.api.ranking.domain;

import com.meorang.api.common.error.BadRequestException;
import java.util.Locale;

public enum RankingPeriod {
    DAILY,
    WEEKLY,
    MONTHLY;

    public static RankingPeriod from(String value) {
        try {
            return RankingPeriod.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadRequestException("period는 daily, weekly, monthly 중 하나여야 합니다.");
        }
    }

    public String toApiValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}

