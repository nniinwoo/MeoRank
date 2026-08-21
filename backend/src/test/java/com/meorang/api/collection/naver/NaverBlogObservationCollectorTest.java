package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class NaverBlogObservationCollectorTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final LocalDate TARGET_DATE = LocalDate.of(2026, 8, 21);

    @Test
    void normalizesDailySearchResultWithoutInventingMetrics() {
        NaverBlogSearchClient searchClient = mock(NaverBlogSearchClient.class);
        HairStyleRepository hairStyleRepository = mock(HairStyleRepository.class);
        HairStyle style = style("shadow-perm", "쉐도우펌");
        when(hairStyleRepository.findAllByOrderByNameAsc()).thenReturn(List.of(style));
        when(searchClient.search("쉐도우펌", 100, 1)).thenReturn(new NaverBlogSearchResponse(
            1,
            1,
            1,
            List.of(item(
                "<b>쉐도우펌</b> &amp; 손질 후기",
                "https://blog.naver.com/example/1",
                "<b>자연스러운</b> 스타일",
                "20260821"
            ))
        ));
        NaverBlogObservationCollector collector = new NaverBlogObservationCollector(
            searchClient,
            hairStyleRepository,
            properties()
        );

        List<CollectedObservation> result = collector.collect(request());

        assertThat(result).singleElement().satisfies(observation -> {
            assertThat(observation.externalId())
                .startsWith("naver-blog:")
                .hasSize(75);
            assertThat(observation.hairStyleSlug()).isEqualTo("shadow-perm");
            assertThat(observation.observedAt())
                .isEqualTo(TARGET_DATE.atStartOfDay(SEOUL).toOffsetDateTime());
            assertThat(observation.contentText())
                .isEqualTo("쉐도우펌 & 손질 후기 자연스러운 스타일");
            assertThat(observation.sourceUrl())
                .isEqualTo("https://blog.naver.com/example/1");
            assertThat(observation.engagementCount()).isZero();
            assertThat(observation.sentiment()).isEqualTo(ObservationSentiment.UNKNOWN);
        });
        verify(searchClient).search("쉐도우펌", 100, 1);
    }

    @Test
    void filtersDocumentsOutsideRequestedDate() {
        NaverBlogSearchClient searchClient = mock(NaverBlogSearchClient.class);
        HairStyleRepository hairStyleRepository = mock(HairStyleRepository.class);
        when(hairStyleRepository.findAllByOrderByNameAsc())
            .thenReturn(List.of(style("shadow-perm", "쉐도우펌")));
        when(searchClient.search("쉐도우펌", 100, 1)).thenReturn(new NaverBlogSearchResponse(
            2,
            1,
            2,
            List.of(
                item("내일 글", "https://blog.naver.com/example/future", "내용", "20260822"),
                item("어제 글", "https://blog.naver.com/example/past", "내용", "20260820")
            )
        ));
        NaverBlogObservationCollector collector = new NaverBlogObservationCollector(
            searchClient,
            hairStyleRepository,
            properties()
        );

        assertThat(collector.collect(request())).isEmpty();
    }

    @Test
    void rejectsCollectionWhenNoStylesExist() {
        NaverBlogSearchClient searchClient = mock(NaverBlogSearchClient.class);
        HairStyleRepository hairStyleRepository = mock(HairStyleRepository.class);
        when(hairStyleRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        NaverBlogObservationCollector collector = new NaverBlogObservationCollector(
            searchClient,
            hairStyleRepository,
            properties()
        );

        assertThatThrownBy(() -> collector.collect(request()))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("수집할 헤어스타일이 없습니다.");
    }

    private CollectionRequest request() {
        OffsetDateTime start = TARGET_DATE.atStartOfDay(SEOUL).toOffsetDateTime();
        return new CollectionRequest(start, start.plusDays(1));
    }

    private HairStyle style(String slug, String name) {
        return new HairStyle(
            slug,
            name,
            "펌",
            "숏",
            "설명",
            "보통",
            "plum",
            List.of("태그")
        );
    }

    private NaverBlogSearchResponse.Item item(
        String title,
        String link,
        String description,
        String postdate
    ) {
        return new NaverBlogSearchResponse.Item(
            title,
            link,
            description,
            "작성자",
            "https://blog.naver.com/example",
            postdate
        );
    }

    private NaverBlogProperties properties() {
        return new NaverBlogProperties(
            "https://naverapihub.apigw.ntruss.com",
            "client-id",
            "client-secret",
            false,
            100,
            1,
            "",
            Duration.ofSeconds(3),
            Duration.ofSeconds(10)
        );
    }
}
