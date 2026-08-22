package com.meorang.api.collection.naver;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.util.List;

public record NaverSearchTrendRequest(
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") LocalDate startDate,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") LocalDate endDate,
    String timeUnit,
    List<KeywordGroup> keywordGroups
) {

    public record KeywordGroup(String groupName, List<String> keywords) {
    }
}
