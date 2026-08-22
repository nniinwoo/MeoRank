package com.meorang.api.collection.naver;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NaverSearchTrendResponse(List<Result> results) {

    public List<Result> resultsOrEmpty() {
        return results == null ? List.of() : results;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(String title, List<String> keywords, List<DataPoint> data) {

        public List<DataPoint> dataOrEmpty() {
            return data == null ? List.of() : data;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DataPoint(LocalDate period, BigDecimal ratio) {
    }
}
