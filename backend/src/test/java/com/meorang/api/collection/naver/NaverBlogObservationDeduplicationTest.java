package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class NaverBlogObservationDeduplicationTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Test
    void samePostCanBeObservedForDifferentStylesWithStableStyleScopedIds() {
        NaverBlogSearchClient searchClient = mock(NaverBlogSearchClient.class);
        HairStyleRepository repository = mock(HairStyleRepository.class);
        HairStyle shadowPerm = style("shadow-perm", "쉐도우펌", "펌");
        HairStyle layeredCut = style("layered-cut", "레이어드컷", "커트");
        when(repository.findAllByOrderByNameAsc())
            .thenReturn(List.of(layeredCut, shadowPerm));

        String sharedUrl = "https://blog.naver.com/example/shared";
        NaverBlogSearchResponse response = new NaverBlogSearchResponse(
            1,
            1,
            1,
            List.of(new NaverBlogSearchResponse.Item(
                "두 스타일 비교",
                sharedUrl,
                "쉐도우펌과 레이어드컷",
                "작성자",
                "https://blog.naver.com/example",
                "20260821"
            ))
        );
        when(searchClient.search("쉐도우펌", 100, 1)).thenReturn(response);
        when(searchClient.search("레이어드컷", 100, 1)).thenReturn(response);

        NaverBlogObservationCollector collector = new NaverBlogObservationCollector(
            searchClient,
            repository,
            properties()
        );
        OffsetDateTime start = LocalDate.of(2026, 8, 21)
            .atStartOfDay(SEOUL)
            .toOffsetDateTime();

        List<CollectedObservation> result = collector.collect(
            new CollectionRequest(start, start.plusDays(1))
        );

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CollectedObservation::sourceUrl)
            .containsOnly(sharedUrl);
        assertThat(result).extracting(CollectedObservation::hairStyleSlug)
            .containsExactly("layered-cut", "shadow-perm");
        assertThat(result).extracting(CollectedObservation::externalId)
            .doesNotHaveDuplicates();
    }

    private HairStyle style(String slug, String name, String category) {
        return new HairStyle(
            slug,
            name,
            category,
            "숏",
            "설명",
            "보통",
            "plum",
            List.of("태그")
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
