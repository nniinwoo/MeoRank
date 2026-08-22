package com.meorang.api.collection.naver;

import java.time.LocalDate;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.collection.naver-keyword-analysis")
public record NaverKeywordAnalysisProperties(
    boolean collectOnStartup,
    String runKey,
    int maxBlogRangeDays
) {

    public void validate() {
        if (maxBlogRangeDays < 1 || maxBlogRangeDays > 62) {
            throw new NaverBlogApiException(
                "키워드 블로그 수집 기간 제한은 1일에서 62일 사이여야 합니다."
            );
        }
    }

    public String resolveBlogRunKey(LocalDate startDate, LocalDate endDate) {
        return resolveRunKey("naver-keyword-blog", startDate, endDate);
    }

    public String resolveTrendRunKey(LocalDate startDate, LocalDate endDate) {
        return resolveRunKey("naver-search-trend", startDate, endDate);
    }

    private String resolveRunKey(String prefix, LocalDate startDate, LocalDate endDate) {
        String suffix = runKey == null || runKey.isBlank()
            ? startDate + ":" + endDate
            : runKey.strip();
        return prefix + ":" + suffix;
    }
}
