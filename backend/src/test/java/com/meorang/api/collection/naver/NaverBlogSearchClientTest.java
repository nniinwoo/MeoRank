package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Duration;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class NaverBlogSearchClientTest {

    private static final String BASE_URL = "https://naverapihub.apigw.ntruss.com";
    private static final String CLIENT_ID = "test-client-id";
    private static final String CLIENT_SECRET = "test-client-secret";
    private static final String ENCODED_QUERY = "%EC%89%90%EB%8F%84%EC%9A%B0%ED%8E%8C";

    private MockRestServiceServer server;
    private NaverBlogSearchClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new NaverBlogSearchClient(builder.build(), properties());
    }

    @Test
    void appliesConfiguredConnectionAndResponseTimeouts() {
        ClientHttpRequestFactorySettings settings = NaverBlogSearchClient.timeoutSettings(
            properties()
        );

        assertThat(settings.connectTimeout()).isEqualTo(Duration.ofSeconds(3));
        assertThat(settings.readTimeout()).isEqualTo(Duration.ofSeconds(10));
    }

    @Test
    void usesNaverApiHubEndpointAndHeaders() {
        server.expect(request -> assertThat(request.getURI().getPath())
                .isEqualTo("/search/v1/blog"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(queryParam("query", ENCODED_QUERY))
            .andExpect(queryParam("display", "100"))
            .andExpect(queryParam("start", "1"))
            .andExpect(queryParam("sort", "date"))
            .andExpect(queryParam("format", "json"))
            .andExpect(header(NaverBlogSearchClient.CLIENT_ID_HEADER, CLIENT_ID))
            .andExpect(header(NaverBlogSearchClient.CLIENT_SECRET_HEADER, CLIENT_SECRET))
            .andRespond(withSuccess(
                """
                {
                  "total": 1,
                  "start": 1,
                  "display": 1,
                  "items": [{
                    "title": "<b>쉐도우펌</b> 후기",
                    "link": "https://blog.naver.com/example/1",
                    "description": "자연스러운 스타일",
                    "bloggername": "작성자",
                    "bloggerlink": "https://blog.naver.com/example",
                    "postdate": "20260821"
                  }]
                }
                """,
                MediaType.APPLICATION_JSON
            ));

        NaverBlogSearchResponse response = client.search("쉐도우펌", 100, 1);

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.itemsOrEmpty()).singleElement()
            .extracting(NaverBlogSearchResponse.Item::link)
            .isEqualTo("https://blog.naver.com/example/1");
        server.verify();
    }

    @Test
    void authenticationFailureReturnsSafeMessage() {
        server.expect(request -> assertThat(request.getURI().getPath())
                .isEqualTo("/search/v1/blog"))
            .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> client.search("쉐도우펌", 100, 1))
            .isInstanceOf(NaverBlogApiException.class)
            .hasMessage("네이버 API 인증 정보 또는 블로그 API 권한을 확인해 주세요.")
            .hasMessageNotContaining(CLIENT_ID)
            .hasMessageNotContaining(CLIENT_SECRET);
        server.verify();
    }

    private NaverBlogProperties properties() {
        return new NaverBlogProperties(
            BASE_URL,
            CLIENT_ID,
            CLIENT_SECRET,
            false,
            100,
            1,
            "",
            Duration.ofSeconds(3),
            Duration.ofSeconds(10)
        );
    }
}
