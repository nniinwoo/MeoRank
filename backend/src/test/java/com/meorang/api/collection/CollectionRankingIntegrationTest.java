package com.meorang.api.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.ObservationCollector;
import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.domain.DataSourceType;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.repository.DataSourceRepository;
import com.meorang.api.collection.repository.ObservationRepository;
import com.meorang.api.collection.service.CollectionIngestionException;
import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.collection.service.ObservationIngestionService;
import com.meorang.api.collection.support.TestObservationCollector;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import com.meorang.api.ranking.service.DailyRankingGenerationResult;
import com.meorang.api.ranking.service.DailyRankingGenerationService;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CollectionRankingIntegrationTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private CollectionRunRepository collectionRunRepository;

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private ObservationIngestionService ingestionService;

    @Autowired
    private DailyRankingGenerationService rankingGenerationService;

    @Autowired
    private RankingSnapshotRepository rankingSnapshotRepository;

    @Autowired
    private HairStyleRepository hairStyleRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void normalCollectionCompletesAndStoresObservation() {
        DataSource source = createSource("normal");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        TestObservationCollector collector = new TestObservationCollector(List.of(
            observation(
                "normal-1",
                "shadow-perm",
                start.plusHours(10),
                "정상 수집 데이터",
                3,
                ObservationSentiment.POSITIVE
            )
        ));

        CollectionResult result = ingest(source, "normal-run", start, collector);
        CollectionRun run = findRun(source, "normal-run");

        assertThat(result.status()).isEqualTo(CollectionRunStatus.COMPLETED);
        assertThat(result.reused()).isFalse();
        assertThat(result.fetchedCount()).isEqualTo(1);
        assertThat(result.insertedCount()).isEqualTo(1);
        assertThat(result.duplicateCount()).isZero();
        assertThat(run.getFinishedAt()).isNotNull();
        assertThat(run.getErrorMessage()).isNull();
        assertThat(observationRepository.countByDataSource(source)).isEqualTo(1);
    }

    @Test
    void sameRunKeyIsReusedWithoutCallingCollectorAgain() {
        DataSource source = createSource("same-run");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        TestObservationCollector collector = new TestObservationCollector(List.of(
            observation(
                "same-run-1",
                "shadow-perm",
                start.plusHours(10),
                "같은 실행 키",
                1,
                ObservationSentiment.NEUTRAL
            )
        ));

        CollectionResult first = ingest(source, "stable-run", start, collector);
        CollectionResult reused = ingest(source, "stable-run", start, collector);

        assertThat(first.reused()).isFalse();
        assertThat(reused.reused()).isTrue();
        assertThat(reused.runId()).isEqualTo(first.runId());
        assertThat(reused.status()).isEqualTo(CollectionRunStatus.COMPLETED);
        assertThat(collector.getInvocationCount()).isEqualTo(1);
        assertThat(collectionRunRepository.countByDataSource(source)).isEqualTo(1);
    }

    @Test
    void duplicateExternalIdAndFingerprintDoNotAddObservations() {
        DataSource source = createSource("duplicates");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        OffsetDateTime observedAt = start.plusHours(10);
        List<CollectedObservation> input = List.of(
            observation("external-1", "shadow-perm", observedAt, "쉐도우펌 좋아요", 12,
                ObservationSentiment.POSITIVE),
            observation("external-1", "shadow-perm", observedAt, "쉐도우펌 좋아요", 12,
                ObservationSentiment.POSITIVE),
            observation("external-2", "layered-cut", observedAt.plusHours(1),
                "레이어드컷은 관리가 편해요", 5, ObservationSentiment.POSITIVE),
            observation("external-3", "shadow-perm", observedAt, "  쉐도우펌   좋아요  ", 99,
                ObservationSentiment.NEGATIVE)
        );
        TestObservationCollector collector = new TestObservationCollector(input);

        CollectionResult first = ingest(source, "duplicate-run-1", start, collector);
        CollectionResult second = ingest(source, "duplicate-run-2", start, collector);

        assertThat(first.insertedCount()).isEqualTo(2);
        assertThat(first.duplicateCount()).isEqualTo(2);
        assertThat(second.status()).isEqualTo(CollectionRunStatus.COMPLETED);
        assertThat(second.insertedCount()).isZero();
        assertThat(second.duplicateCount()).isEqualTo(4);
        assertThat(observationRepository.countByDataSource(source)).isEqualTo(2);
    }

    @Test
    void collectorExceptionLeavesSafeFailedRunAndFailedRunKeyIsReused() {
        DataSource source = createSource("collector-failure");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        AtomicInteger firstCalls = new AtomicInteger();
        ObservationCollector failingCollector = request -> {
            firstCalls.incrementAndGet();
            throw new IllegalStateException(
                "api-key=fake-sensitive-value 원문 전체와 개인정보가 포함된 내부 오류"
            );
        };

        assertThatThrownBy(() -> ingest(source, "failed-run", start, failingCollector))
            .isInstanceOf(CollectionIngestionException.class)
            .hasMessage("수집기 실행에 실패했습니다.");

        CollectionRun failed = findRun(source, "failed-run");
        assertThat(failed.getStatus()).isEqualTo(CollectionRunStatus.FAILED);
        assertThat(failed.getFinishedAt()).isNotNull();
        assertThat(failed.getErrorMessage())
            .isEqualTo("COLLECTOR_ERROR: 수집기 실행 중 오류가 발생했습니다.")
            .doesNotContain("fake-sensitive-value", "원문", "개인정보");
        assertThat(observationRepository.countByDataSource(source)).isZero();

        AtomicInteger retryCalls = new AtomicInteger();
        CollectionResult reused = ingest(source, "failed-run", start, request -> {
            retryCalls.incrementAndGet();
            return List.of();
        });
        assertThat(reused.reused()).isTrue();
        assertThat(reused.status()).isEqualTo(CollectionRunStatus.FAILED);
        assertThat(firstCalls).hasValue(1);
        assertThat(retryCalls).hasValue(0);
    }

    @Test
    void observationOutsideRequestedWindowIsRejectedAndRecordedAsFailed() {
        DataSource source = createSource("outside-window");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        TestObservationCollector collector = new TestObservationCollector(List.of(
            observation(
                "outside-1",
                "shadow-perm",
                start.plusDays(1),
                "저장되면 안 되는 원문",
                0,
                ObservationSentiment.UNKNOWN
            )
        ));

        assertThatThrownBy(() -> ingest(source, "outside-run", start, collector))
            .isInstanceOf(CollectionIngestionException.class)
            .hasMessageContaining("관측 시각이 수집 기간을 벗어났습니다.");

        CollectionRun failed = findRun(source, "outside-run");
        assertThat(failed.getStatus()).isEqualTo(CollectionRunStatus.FAILED);
        assertThat(failed.getErrorMessage())
            .contains("VALIDATION_ERROR")
            .doesNotContain("저장되면 안 되는 원문");
        assertThat(observationRepository.countByDataSource(source)).isZero();
    }

    @Test
    void blankOverLengthAndNullCollectorResultsAreRejectedBeforeStorage() {
        DataSource source = createSource("invalid-values");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        List<InvalidCase> cases = new ArrayList<>();
        cases.add(invalid("blank-id", List.of(observation(
            "   ", "shadow-perm", start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("blank-slug", List.of(observation(
            "invalid-2", "   ", start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("blank-content", List.of(observation(
            "invalid-3", "shadow-perm", start.plusHours(1), "   ", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("null-id", List.of(observation(
            null, "shadow-perm", start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("null-slug", List.of(observation(
            "invalid-null-slug", null, start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("null-content", List.of(observation(
            "invalid-null-content", "shadow-perm", start.plusHours(1), null, 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("null-observed-at", List.of(observation(
            "invalid-null-time", "shadow-perm", null, "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("long-id", List.of(observation(
            "x".repeat(161), "shadow-perm", start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("long-slug", List.of(observation(
            "invalid-5", "x".repeat(81), start.plusHours(1), "내용", 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("long-content", List.of(observation(
            "invalid-6", "shadow-perm", start.plusHours(1), "x".repeat(2001), 0,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("blank-source-url", List.of(new CollectedObservation(
            "invalid-url-blank",
            "shadow-perm",
            start.plusHours(1),
            "내용",
            0,
            ObservationSentiment.NEUTRAL,
            "   "
        ))));
        cases.add(invalid("long-source-url", List.of(new CollectedObservation(
            "invalid-url-long",
            "shadow-perm",
            start.plusHours(1),
            "내용",
            0,
            ObservationSentiment.NEUTRAL,
            "x".repeat(1001)
        ))));
        cases.add(invalid("negative-engagement", List.of(observation(
            "invalid-7", "shadow-perm", start.plusHours(1), "내용", -1,
            ObservationSentiment.NEUTRAL
        ))));
        cases.add(invalid("null-sentiment", List.of(observation(
            "invalid-8", "shadow-perm", start.plusHours(1), "내용", 0, null
        ))));
        cases.add(new InvalidCase("null-item", request -> {
            List<CollectedObservation> items = new ArrayList<>();
            items.add(null);
            return items;
        }));
        cases.add(new InvalidCase("null-list", request -> null));

        for (InvalidCase invalidCase : cases) {
            assertThatThrownBy(() -> ingest(
                source,
                invalidCase.runKey(),
                start,
                invalidCase.collector()
            )).isInstanceOf(CollectionIngestionException.class);
            assertThat(findRun(source, invalidCase.runKey()).getStatus())
                .isEqualTo(CollectionRunStatus.FAILED);
        }

        assertThat(observationRepository.countByDataSource(source)).isZero();
    }

    @Test
    void unknownStyleRollsBackAllObservationsAndLeavesFailedRun() {
        DataSource source = createSource("unknown-style");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        TestObservationCollector collector = new TestObservationCollector(List.of(
            observation("known-first", "shadow-perm", start.plusHours(1),
                "먼저 검증되는 정상 항목", 1, ObservationSentiment.POSITIVE),
            observation("unknown-second", "private-unknown-slug", start.plusHours(2),
                "노출하면 안 되는 원문", 1, ObservationSentiment.NEGATIVE)
        ));

        assertThatThrownBy(() -> ingest(source, "unknown-run", start, collector))
            .isInstanceOf(CollectionIngestionException.class)
            .hasMessageContaining("등록되지 않은 헤어스타일");

        CollectionRun failed = findRun(source, "unknown-run");
        assertThat(failed.getStatus()).isEqualTo(CollectionRunStatus.FAILED);
        assertThat(failed.getFetchedCount()).isEqualTo(2);
        assertThat(failed.getInsertedCount()).isZero();
        assertThat(failed.getErrorMessage())
            .doesNotContain("private-unknown-slug", "노출하면 안 되는 원문");
        assertThat(observationRepository.countByDataSource(source)).isZero();
    }

    @Test
    void concurrentSameRunKeyCallsCollectorOnlyOnce() throws Exception {
        DataSource source = createSource("concurrent-run");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        AtomicInteger collectorCalls = new AtomicInteger();
        CountDownLatch collectorStarted = new CountDownLatch(1);
        CountDownLatch releaseCollector = new CountDownLatch(1);
        ObservationCollector collector = request -> {
            collectorCalls.incrementAndGet();
            collectorStarted.countDown();
            await(releaseCollector);
            return List.of(observation(
                "concurrent-run-1",
                "shadow-perm",
                start.plusHours(1),
                "동시 실행",
                1,
                ObservationSentiment.POSITIVE
            ));
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            CountDownLatch startGate = new CountDownLatch(1);
            Future<CollectionResult> first = executor.submit(() -> {
                await(startGate);
                return ingest(source, "one-run-key", start, collector);
            });
            Future<CollectionResult> second = executor.submit(() -> {
                await(startGate);
                return ingest(source, "one-run-key", start, collector);
            });

            startGate.countDown();
            assertThat(collectorStarted.await(5, TimeUnit.SECONDS)).isTrue();
            releaseCollector.countDown();
            List<CollectionResult> results = List.of(
                first.get(5, TimeUnit.SECONDS),
                second.get(5, TimeUnit.SECONDS)
            );

            assertThat(collectorCalls).hasValue(1);
            assertThat(results).filteredOn(CollectionResult::reused).hasSize(1);
            assertThat(collectionRunRepository.countByDataSource(source)).isEqualTo(1);
            assertThat(observationRepository.countByDataSource(source)).isEqualTo(1);
        } finally {
            releaseCollector.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentDuplicateObservationIsHandledWithoutLeakingConstraintException()
        throws Exception {
        DataSource source = createSource("concurrent-observation");
        OffsetDateTime start = startOf(LocalDate.now(SEOUL));
        CyclicBarrier collectorBarrier = new CyclicBarrier(2);
        ObservationCollector collector = request -> {
            await(collectorBarrier);
            return List.of(observation(
                "same-observation",
                "shadow-perm",
                start.plusHours(1),
                "같은 관측",
                1,
                ObservationSentiment.POSITIVE
            ));
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<CollectionResult> first = executor.submit(
                () -> ingest(source, "concurrent-a", start, collector)
            );
            Future<CollectionResult> second = executor.submit(
                () -> ingest(source, "concurrent-b", start, collector)
            );
            List<CollectionResult> results = List.of(
                first.get(10, TimeUnit.SECONDS),
                second.get(10, TimeUnit.SECONDS)
            );

            assertThat(results)
                .extracting(CollectionResult::status)
                .containsOnly(CollectionRunStatus.COMPLETED);
            assertThat(results).extracting(CollectionResult::insertedCount)
                .containsExactlyInAnyOrder(0, 1);
            assertThat(results).extracting(CollectionResult::duplicateCount)
                .containsExactlyInAnyOrder(0, 1);
            assertThat(observationRepository.countByDataSource(source)).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void noObservationFailureDoesNotDeleteExistingSnapshot() {
        LocalDate targetDate = LocalDate.now(SEOUL).minusDays(30);
        HairStyle style = hairStyleRepository.findBySlug("shadow-perm").orElseThrow();
        rankingSnapshotRepository.saveAndFlush(new RankingSnapshot(
            style,
            RankingPeriod.DAILY,
            targetDate,
            1,
            new BigDecimal("77.00"),
            0,
            1,
            new BigDecimal("0.5000"),
            "TEST_EXISTING_V1",
            OffsetDateTime.now(SEOUL)
        ));

        assertThatThrownBy(() -> rankingGenerationService.generate(targetDate))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("해당 날짜에 랭킹을 생성할 관측 데이터가 없습니다.");

        assertThat(rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, targetDate))
            .singleElement()
            .extracting(RankingSnapshot::getScore)
            .isEqualTo(new BigDecimal("77.00"));
    }

    @Test
    void futureDailyRankingDateIsRejected() {
        assertThatThrownBy(() -> rankingGenerationService.generate(
            LocalDate.now(SEOUL).plusDays(1)
        ))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("미래 날짜의 랭킹은 생성할 수 없습니다.");
    }

    @Test
    void sameDateRegenerationIsStableAndGeneratedSnapshotIsReturnedByApi()
        throws Exception {
        DataSource source = createSource("ranking-api");
        LocalDate targetDate = LocalDate.now(SEOUL);
        OffsetDateTime start = startOf(targetDate);
        TestObservationCollector collector = new TestObservationCollector(List.of(
            observation("rank-1", "shadow-perm", start.plusHours(9), "쉐도우펌 반응 1", 40,
                ObservationSentiment.POSITIVE),
            observation("rank-2", "shadow-perm", start.plusHours(12), "쉐도우펌 반응 2", 30,
                ObservationSentiment.POSITIVE),
            observation("rank-3", "shadow-perm", start.plusHours(18), "쉐도우펌 반응 3", 20,
                ObservationSentiment.POSITIVE),
            observation("rank-4", "layered-cut", start.plusHours(11), "레이어드컷 반응 1", 8,
                ObservationSentiment.NEUTRAL),
            observation("rank-5", "layered-cut", start.plusHours(15), "레이어드컷 반응 2", 7,
                ObservationSentiment.NEGATIVE),
            observation("rank-6", "comma-hair", start.plusHours(13), "콤마헤어 반응", 2,
                ObservationSentiment.UNKNOWN)
        ));
        ingest(source, "ranking-run", start, collector);

        DailyRankingGenerationResult first = rankingGenerationService.generate(targetDate);
        List<RankingValue> firstValues = rankingValues(targetDate);
        DailyRankingGenerationResult regenerated = rankingGenerationService.generate(targetDate);
        List<RankingValue> regeneratedValues = rankingValues(targetDate);

        assertThat(first.rankingCount()).isEqualTo(3);
        assertThat(regenerated.rankingCount()).isEqualTo(3);
        assertThat(regeneratedValues).isEqualTo(firstValues);
        assertThat(regeneratedValues)
            .extracting(RankingValue::score)
            .containsExactly(
                new BigDecimal("95.42"),
                new BigDecimal("51.04"),
                new BigDecimal("36.95")
            );
        assertThat(rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, targetDate))
            .extracting(RankingSnapshot::getScoringVersion)
            .containsOnly(DailyRankingGenerationService.SCORING_VERSION);

        mockMvc.perform(get("/api/rankings").param("period", "daily"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.snapshotDate").value(targetDate.toString()))
            .andExpect(jsonPath("$.scoringVersion").value("DAILY_V1"))
            .andExpect(jsonPath("$.generatedAt").isNotEmpty())
            .andExpect(jsonPath("$.isDemo").value(false))
            .andExpect(jsonPath("$.rankings", hasSize(3)))
            .andExpect(jsonPath("$.rankings[0].slug").value("shadow-perm"))
            .andExpect(jsonPath("$.rankings[0].mentionCount").value(3))
            .andExpect(jsonPath("$.rankings[0].score").value(95.42))
            .andExpect(jsonPath("$.rankings[2].positiveRatio").value(0.5));
    }

    @Test
    void rankChangeUsesMostRecentPreviousDailySnapshot() {
        DataSource source = createSource("rank-change");
        LocalDate today = LocalDate.now(SEOUL);
        LocalDate yesterday = today.minusDays(1);
        OffsetDateTime yesterdayStart = startOf(yesterday);
        OffsetDateTime todayStart = startOf(today);

        ingest(source, "rank-change-yesterday", yesterdayStart,
            new TestObservationCollector(List.of(
                observation("previous-1", "shadow-perm", yesterdayStart.plusHours(8),
                    "어제 쉐도우 1", 10, ObservationSentiment.POSITIVE),
                observation("previous-2", "shadow-perm", yesterdayStart.plusHours(9),
                    "어제 쉐도우 2", 8, ObservationSentiment.POSITIVE),
                observation("previous-3", "layered-cut", yesterdayStart.plusHours(10),
                    "어제 레이어드", 1, ObservationSentiment.NEUTRAL)
            )));
        rankingGenerationService.generate(yesterday);

        ingest(source, "rank-change-today", todayStart,
            new TestObservationCollector(List.of(
                observation("current-1", "layered-cut", todayStart.plusHours(8),
                    "오늘 레이어드 1", 10, ObservationSentiment.POSITIVE),
                observation("current-2", "layered-cut", todayStart.plusHours(9),
                    "오늘 레이어드 2", 8, ObservationSentiment.POSITIVE),
                observation("current-3", "shadow-perm", todayStart.plusHours(10),
                    "오늘 쉐도우", 1, ObservationSentiment.NEUTRAL)
            )));
        rankingGenerationService.generate(today);

        List<RankingSnapshot> current = rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, today);
        assertThat(current).extracting(snapshot -> snapshot.getHairStyle().getSlug())
            .containsExactly("layered-cut", "shadow-perm");
        assertThat(current).extracting(RankingSnapshot::getRankChange)
            .containsExactly(1, -1);
    }

    private DataSource createSource(String suffix) {
        return dataSourceRepository.saveAndFlush(
            new DataSource("test-" + suffix, "테스트 출처", DataSourceType.TEST)
        );
    }

    private CollectionResult ingest(
        DataSource source,
        String runKey,
        OffsetDateTime start,
        ObservationCollector collector
    ) {
        return ingestionService.ingest(
            source.getSourceKey(),
            runKey,
            start,
            start.plusDays(1),
            collector
        );
    }

    private CollectionRun findRun(DataSource source, String runKey) {
        return collectionRunRepository.findByDataSourceSourceKeyAndRunKey(
            source.getSourceKey(),
            runKey
        ).orElseThrow();
    }

    private OffsetDateTime startOf(LocalDate date) {
        return date.atStartOfDay(SEOUL).toOffsetDateTime();
    }

    private InvalidCase invalid(String runKey, List<CollectedObservation> observations) {
        return new InvalidCase(runKey, new TestObservationCollector(observations));
    }

    private CollectedObservation observation(
        String externalId,
        String slug,
        OffsetDateTime observedAt,
        String content,
        int engagementCount,
        ObservationSentiment sentiment
    ) {
        return new CollectedObservation(
            externalId,
            slug,
            observedAt,
            content,
            engagementCount,
            sentiment
        );
    }

    private List<RankingValue> rankingValues(LocalDate date) {
        return rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, date)
            .stream()
            .map(snapshot -> new RankingValue(
                snapshot.getHairStyle().getSlug(),
                snapshot.getRank(),
                snapshot.getScore(),
                snapshot.getRankChange(),
                snapshot.getMentionCount(),
                snapshot.getPositiveRatio()
            ))
            .toList();
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("테스트 대기 시간이 초과되었습니다.");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("테스트 대기가 중단되었습니다.");
        }
    }

    private void await(CyclicBarrier barrier) {
        try {
            barrier.await(5, TimeUnit.SECONDS);
        } catch (Exception exception) {
            throw new IllegalStateException("테스트 동기화에 실패했습니다.");
        }
    }

    private record InvalidCase(String runKey, ObservationCollector collector) {
    }

    private record RankingValue(
        String slug,
        int rank,
        BigDecimal score,
        int rankChange,
        int mentionCount,
        BigDecimal positiveRatio
    ) {
    }
}
