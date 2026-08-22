package com.meorang.api.collection.naver;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.collection.naver-search-trend")
public record NaverSearchTrendProperties(
    String baseUrl,
    String clientId,
    String clientSecret,
    Duration connectTimeout,
    Duration readTimeout
) {

    public void validate() {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new NaverBlogApiException("네이버 API 주소가 설정되지 않았습니다.");
        }
        if (clientId == null || clientId.isBlank()
            || clientSecret == null || clientSecret.isBlank()) {
            throw new NaverBlogApiException(
                "네이버 API Client ID와 Client Secret을 설정해 주세요."
            );
        }
        validateTimeouts();
    }

    public void validateTimeouts() {
        validateTimeout(connectTimeout, "연결");
        validateTimeout(readTimeout, "응답");
    }

    private void validateTimeout(Duration timeout, String label) {
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new NaverBlogApiException(
                "네이버 검색어 트렌드 API " + label + " 제한 시간은 0초보다 커야 합니다."
            );
        }
    }
}
