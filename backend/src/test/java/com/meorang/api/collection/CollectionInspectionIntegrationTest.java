package com.meorang.api.collection;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.collection.service.ObservationIngestionService;
import com.meorang.api.collection.support.TestObservationCollector;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CollectionInspectionIntegrationTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Autowired
    private ObservationIngestionService ingestionService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsLatestNaverRunAndRecentObservationsWithoutInternalIdentifiers()
        throws Exception {
        OffsetDateTime windowStart = LocalDate.now(SEOUL)
            .atStartOfDay(SEOUL)
            .toOffsetDateTime();
        ingestionService.ingest(
            "naver-blog",
            "inspection-test",
            windowStart,
            windowStart.plusDays(1),
            new TestObservationCollector(List.of(
                new CollectedObservation(
                    "private-external-id",
                    "shadow-perm",
                    windowStart.plusHours(10),
                    "쉐도우펌 검색 결과 제목과 요약",
                    0,
                    ObservationSentiment.UNKNOWN,
                    "https://blog.naver.com/example/1"
                )
            ))
        );

        mockMvc.perform(get("/api/collections/naver-blog").param("limit", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sourceKey").value("naver-blog"))
            .andExpect(jsonPath("$.totalObservationCount").value(1))
            .andExpect(jsonPath("$.latestRun.runKey").value("inspection-test"))
            .andExpect(jsonPath("$.latestRun.status").value("COMPLETED"))
            .andExpect(jsonPath("$.latestRun.fetchedCount").value(1))
            .andExpect(jsonPath("$.latestRun.insertedCount").value(1))
            .andExpect(jsonPath("$.latestRun.duplicateCount").value(0))
            .andExpect(jsonPath("$.latestRun.errorMessage").doesNotExist())
            .andExpect(jsonPath("$.observations", hasSize(1)))
            .andExpect(jsonPath("$.observations[0].styleSlug").value("shadow-perm"))
            .andExpect(jsonPath("$.observations[0].styleName").value("쉐도우펌"))
            .andExpect(jsonPath("$.observations[0].contentText")
                .value("쉐도우펌 검색 결과 제목과 요약"))
            .andExpect(jsonPath("$.observations[0].sourceUrl")
                .value("https://blog.naver.com/example/1"))
            .andExpect(jsonPath("$.observations[0].externalId").doesNotExist())
            .andExpect(jsonPath("$.observations[0].fingerprint").doesNotExist());
    }

    @Test
    void rejectsLimitOutsideSafeRange() throws Exception {
        mockMvc.perform(get("/api/collections/naver-blog").param("limit", "101"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
            .andExpect(jsonPath("$.message").value("limit은 1 이상 100 이하여야 합니다."));
    }
}
