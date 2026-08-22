package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class NaverSearchTrendClientTest {

    private static final String BASE_URL = "https://naverapihub.apigw.ntruss.com";
    private static final String CLIENT_ID = "test-client-id";
    private static final String CLIENT_SECRET = "test-client-secret";

    private MockRestServiceServer server;
    private NaverSearchTrendClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new NaverSearchTrendClient(builder.build(), properties());
    }

    @Test
    void sendsKeywordGroupsToOfficialTrendEndpoint() {
        server.expect(request -> assertThat(request.getURI().getPath())
                .isEqualTo("/search-trend/v1/search"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header(NaverBlogSearchClient.CLIENT_ID_HEADER, CLIENT_ID))
            .andExpect(header(NaverBlogSearchClient.CLIENT_SECRET_HEADER, CLIENT_SECRET))
            .andExpect(content().json("""
                {
                  "startDate": "2026-07-01",
                  "endDate": "2026-08-21",
                  "timeUnit": "date",
                  "keywordGroups": [{
                    "groupName": "hair-style",
                    "keywords": ["헤어스타일", "머리스타일"]
                  }]
                }
                """))
            .andRespond(withSuccess("""
                {
                  "results": [{
                    "title": "hair-style",
                    "keywords": ["헤어스타일", "머리스타일"],
                    "data": [{"period": "2026-08-21", "ratio": 50.25}]
                  }]
                }
                """, MediaType.APPLICATION_JSON));

        NaverSearchTrendResponse response = client.search(new NaverSearchTrendRequest(
            LocalDate.of(2026, 7, 1),
            LocalDate.of(2026, 8, 21),
            "date",
            List.of(new NaverSearchTrendRequest.KeywordGroup(
                "hair-style", List.of("헤어스타일", "머리스타일")
            ))
        ));

        assertThat(response.resultsOrEmpty()).singleElement().satisfies(result -> {
            assertThat(result.title()).isEqualTo("hair-style");
            assertThat(result.dataOrEmpty()).singleElement()
                .satisfies(point -> assertThat(point.ratio().toPlainString())
                    .isEqualTo("50.25"));
        });
        server.verify();
    }

    @Test
    void permissionFailureDoesNotExposeCredentials() {
        server.expect(request -> assertThat(request.getURI().getPath())
                .isEqualTo("/search-trend/v1/search"))
            .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThatThrownBy(() -> client.search(new NaverSearchTrendRequest(
            LocalDate.of(2026, 7, 1),
            LocalDate.of(2026, 8, 21),
            "date",
            List.of()
        )))
            .isInstanceOf(NaverBlogApiException.class)
            .hasMessage("네이버 API 인증 정보 또는 검색어 트렌드 API 권한을 확인해 주세요.")
            .hasMessageNotContaining(CLIENT_ID)
            .hasMessageNotContaining(CLIENT_SECRET);
        server.verify();
    }

    private NaverSearchTrendProperties properties() {
        return new NaverSearchTrendProperties(
            BASE_URL,
            CLIENT_ID,
            CLIENT_SECRET,
            Duration.ofSeconds(3),
            Duration.ofSeconds(10)
        );
    }
}
