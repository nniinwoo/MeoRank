package com.meorang.api.collection.naver;

import java.time.LocalDate;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.collection.naver-blog")
public record NaverBlogProperties(
    String baseUrl,
    String clientId,
    String clientSecret,
    boolean collectOnStartup,
    int display,
    int maxPagesPerStyle,
    String runKey
) {

    private static final int MAX_DISPLAY = 100;
    private static final int MAX_PAGES = 10;

    public void validateForCollection() {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new NaverBlogApiException("네이버 API 주소가 설정되지 않았습니다.");
        }
        if (clientId == null || clientId.isBlank()
            || clientSecret == null || clientSecret.isBlank()) {
            throw new NaverBlogApiException(
                "네이버 API Client ID와 Client Secret을 설정해 주세요."
            );
        }
        if (display < 1 || display > MAX_DISPLAY) {
            throw new NaverBlogApiException(
                "네이버 블로그 페이지 크기는 1에서 100 사이여야 합니다."
            );
        }
        if (maxPagesPerStyle < 1 || maxPagesPerStyle > MAX_PAGES) {
            throw new NaverBlogApiException(
                "스타일별 최대 수집 페이지는 1에서 10 사이여야 합니다."
            );
        }
    }

    public String resolveRunKey(LocalDate collectionDate) {
        if (runKey != null && !runKey.isBlank()) {
            return runKey.strip();
        }
        return "naver-blog:" + collectionDate;
    }
}
