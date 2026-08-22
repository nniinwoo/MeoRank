package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.domain.DataSourceType;
import com.meorang.api.collection.domain.Observation;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.collection.repository.DataSourceRepository;
import com.meorang.api.collection.repository.ObservationRepository;
import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.collection.service.ObservationIngestionService;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.collection.naver-blog.collect-on-startup=false")
class NaverBlogCollectionIntegrationTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private ObservationIngestionService ingestionService;

    @Test
    void migrationRegistersNaverSourceAndPersistsOriginalUrl() {
        DataSource source = dataSourceRepository
            .findBySourceKey(NaverBlogDailyCollectionService.SOURCE_KEY)
            .orElseThrow();
        LocalDate date = LocalDate.now(SEOUL).minusDays(1);
        OffsetDateTime start = date.atStartOfDay(SEOUL).toOffsetDateTime();
        String sourceUrl = "https://blog.naver.com/meorang/test-post";

        CollectionResult result = ingestionService.ingest(
            source.getSourceKey(),
            "naver-blog-integration:" + date,
            start,
            start.plusDays(1),
            request -> List.of(new CollectedObservation(
                "naver-blog:integration-test",
                "shadow-perm",
                start.plusHours(1),
                "쉐도우펌 블로그 관측 테스트",
                0,
                ObservationSentiment.UNKNOWN,
                "  " + sourceUrl + "  "
            ))
        );

        assertThat(source.getSourceType()).isEqualTo(DataSourceType.NAVER);
        assertThat(result.status()).isEqualTo(CollectionRunStatus.COMPLETED);
        assertThat(result.insertedCount()).isEqualTo(1);
        assertThat(observationRepository.findAll())
            .filteredOn(observation -> sourceUrl.equals(observation.getSourceUrl()))
            .singleElement()
            .extracting(Observation::getSourceUrl)
            .isEqualTo(sourceUrl);
    }
}
