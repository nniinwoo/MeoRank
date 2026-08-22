package com.meorang.api.collection.naver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NaverBlogSearchClient {

    static final String CLIENT_ID_HEADER = "X-NCP-APIGW-API-KEY-ID";
    static final String CLIENT_SECRET_HEADER = "X-NCP-APIGW-API-KEY";

    private final RestClient restClient;
    private final NaverBlogProperties properties;

    @Autowired
    public NaverBlogSearchClient(
        RestClient.Builder restClientBuilder,
        NaverBlogProperties properties
    ) {
        this(
            restClientBuilder
                .baseUrl(properties.baseUrl())
                .requestFactory(createRequestFactory(properties))
                .build(),
            properties
        );
    }

    NaverBlogSearchClient(RestClient restClient, NaverBlogProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    static ClientHttpRequestFactorySettings timeoutSettings(
        NaverBlogProperties properties
    ) {
        properties.validateHttpTimeouts();
        return ClientHttpRequestFactorySettings.defaults()
            .withConnectTimeout(properties.connectTimeout())
            .withReadTimeout(properties.readTimeout());
    }

    private static ClientHttpRequestFactory createRequestFactory(
        NaverBlogProperties properties
    ) {
        return ClientHttpRequestFactoryBuilder.detect().build(
            timeoutSettings(properties)
        );
    }

    public NaverBlogSearchResponse search(String query, int display, int start) {
        properties.validateForCollection();
        if (query == null || query.isBlank()) {
            throw new NaverBlogApiException("네이버 블로그 검색어는 필수입니다.");
        }

        try {
            NaverBlogSearchResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/search/v1/blog")
                    .queryParam("query", query.strip())
                    .queryParam("display", display)
                    .queryParam("start", start)
                    .queryParam("sort", "date")
                    .queryParam("format", "json")
                    .build())
                .accept(MediaType.APPLICATION_JSON)
                .header(CLIENT_ID_HEADER, properties.clientId())
                .header(CLIENT_SECRET_HEADER, properties.clientSecret())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, errorResponse) -> {
                    throw safeStatusException(errorResponse.getStatusCode());
                })
                .body(NaverBlogSearchResponse.class);
            if (response == null) {
                throw new NaverBlogApiException(
                    "네이버 블로그 API가 빈 응답을 반환했습니다."
                );
            }
            return response;
        } catch (NaverBlogApiException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new NaverBlogApiException(
                "네이버 블로그 API에 연결하지 못했습니다."
            );
        }
    }

    private NaverBlogApiException safeStatusException(HttpStatusCode status) {
        int statusCode = status.value();
        if (statusCode == 401 || statusCode == 403) {
            return new NaverBlogApiException(
                "네이버 API 인증 정보 또는 블로그 API 권한을 확인해 주세요."
            );
        }
        if (statusCode == 429) {
            return new NaverBlogApiException(
                "네이버 API 호출 한도에 도달했습니다."
            );
        }
        if (status.is5xxServerError()) {
            return new NaverBlogApiException(
                "네이버 API 서비스가 일시적으로 응답하지 않습니다."
            );
        }
        return new NaverBlogApiException("네이버 블로그 API 요청에 실패했습니다.");
    }
}
