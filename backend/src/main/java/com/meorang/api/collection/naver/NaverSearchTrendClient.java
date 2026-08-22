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
public class NaverSearchTrendClient {

    private final RestClient restClient;
    private final NaverSearchTrendProperties properties;

    @Autowired
    public NaverSearchTrendClient(
        RestClient.Builder builder,
        NaverSearchTrendProperties properties
    ) {
        this(
            builder
                .baseUrl(properties.baseUrl())
                .requestFactory(createRequestFactory(properties))
                .build(),
            properties
        );
    }

    NaverSearchTrendClient(RestClient restClient, NaverSearchTrendProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    private static ClientHttpRequestFactory createRequestFactory(
        NaverSearchTrendProperties properties
    ) {
        properties.validateTimeouts();
        ClientHttpRequestFactorySettings settings =
            ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(properties.connectTimeout())
                .withReadTimeout(properties.readTimeout());
        return ClientHttpRequestFactoryBuilder.detect().build(settings);
    }

    public NaverSearchTrendResponse search(NaverSearchTrendRequest request) {
        properties.validate();
        try {
            NaverSearchTrendResponse response = restClient.post()
                .uri("/search-trend/v1/search")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .header(NaverBlogSearchClient.CLIENT_ID_HEADER, properties.clientId())
                .header(NaverBlogSearchClient.CLIENT_SECRET_HEADER, properties.clientSecret())
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (httpRequest, httpResponse) -> {
                    throw safeStatusException(httpResponse.getStatusCode());
                })
                .body(NaverSearchTrendResponse.class);
            if (response == null) {
                throw new NaverBlogApiException(
                    "네이버 검색어 트렌드 API가 빈 응답을 반환했습니다."
                );
            }
            return response;
        } catch (NaverBlogApiException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new NaverBlogApiException(
                "네이버 검색어 트렌드 API에 연결하지 못했습니다."
            );
        }
    }

    private NaverBlogApiException safeStatusException(HttpStatusCode status) {
        int statusCode = status.value();
        if (statusCode == 401 || statusCode == 403) {
            return new NaverBlogApiException(
                "네이버 API 인증 정보 또는 검색어 트렌드 API 권한을 확인해 주세요."
            );
        }
        if (statusCode == 429) {
            return new NaverBlogApiException("네이버 API 호출 한도에 도달했습니다.");
        }
        if (status.is5xxServerError()) {
            return new NaverBlogApiException(
                "네이버 API 서비스가 일시적으로 응답하지 않습니다."
            );
        }
        return new NaverBlogApiException("네이버 검색어 트렌드 API 요청에 실패했습니다.");
    }
}
