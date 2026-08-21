package com.meorang.api.ranking.service;

import com.meorang.api.collection.domain.Observation;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.collection.repository.ObservationRepository;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import com.meorang.api.style.domain.HairStyle;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DailyRankingGenerationService {

    public static final String SCORING_VERSION = "DAILY_V1";
    private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

    private final ObservationRepository observationRepository;
    private final RankingSnapshotRepository rankingSnapshotRepository;

    public DailyRankingGenerationService(
        ObservationRepository observationRepository,
        RankingSnapshotRepository rankingSnapshotRepository
    ) {
        this.observationRepository = observationRepository;
        this.rankingSnapshotRepository = rankingSnapshotRepository;
    }

    @Transactional
    public DailyRankingGenerationResult generate(LocalDate snapshotDate) {
        if (snapshotDate == null) {
            throw new BadRequestException("랭킹 기준일은 필수입니다.");
        }
        if (snapshotDate.isAfter(LocalDate.now(SERVICE_ZONE))) {
            throw new BadRequestException("미래 날짜의 랭킹은 생성할 수 없습니다.");
        }

        OffsetDateTime windowStart = snapshotDate.atStartOfDay(SERVICE_ZONE).toOffsetDateTime();
        OffsetDateTime windowEnd = snapshotDate.plusDays(1)
            .atStartOfDay(SERVICE_ZONE)
            .toOffsetDateTime();
        List<Observation> observations = observationRepository
            .findByObservedAtGreaterThanEqualAndObservedAtLessThan(windowStart, windowEnd);
        if (observations.isEmpty()) {
            throw new BadRequestException("해당 날짜에 랭킹을 생성할 관측 데이터가 없습니다.");
        }

        Map<HairStyle, List<Observation>> byStyle = observations.stream()
            .collect(Collectors.groupingBy(Observation::getHairStyle));
        List<StyleMetrics> metrics = byStyle.entrySet().stream()
            .map(entry -> calculateMetrics(entry.getKey(), entry.getValue(), windowStart, windowEnd))
            .toList();

        int maxMentions = metrics.stream().mapToInt(StyleMetrics::mentionCount).max().orElse(1);
        double maxEngagementLog = metrics.stream()
            .mapToDouble(metric -> Math.log1p(metric.engagementCount()))
            .max()
            .orElse(0);
        List<ScoredStyle> scoredStyles = metrics.stream()
            .map(metric -> score(metric, maxMentions, maxEngagementLog))
            .sorted(
                Comparator.comparingDouble(ScoredStyle::rawScore).reversed()
                    .thenComparing(
                        Comparator.comparingInt(
                            (ScoredStyle style) -> style.metrics().mentionCount()
                        ).reversed()
                    )
                    .thenComparing(style -> style.metrics().hairStyle().getName())
            )
            .toList();

        Map<String, Integer> previousRanks = findPreviousRanks(snapshotDate);
        List<RankingSnapshot> existing = rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, snapshotDate);
        if (!existing.isEmpty()) {
            rankingSnapshotRepository.deleteAll(existing);
            rankingSnapshotRepository.flush();
        }

        OffsetDateTime generatedAt = OffsetDateTime.now(SERVICE_ZONE);
        List<RankingSnapshot> snapshots = new ArrayList<>();
        for (int index = 0; index < scoredStyles.size(); index++) {
            ScoredStyle scoredStyle = scoredStyles.get(index);
            StyleMetrics styleMetrics = scoredStyle.metrics();
            int rank = index + 1;
            int rankChange = previousRanks.containsKey(styleMetrics.hairStyle().getSlug())
                ? previousRanks.get(styleMetrics.hairStyle().getSlug()) - rank
                : 0;
            snapshots.add(new RankingSnapshot(
                styleMetrics.hairStyle(),
                RankingPeriod.DAILY,
                snapshotDate,
                rank,
                BigDecimal.valueOf(scoredStyle.rawScore()).setScale(2, RoundingMode.HALF_UP),
                rankChange,
                styleMetrics.mentionCount(),
                BigDecimal.valueOf(styleMetrics.positiveRatio()).setScale(4, RoundingMode.HALF_UP),
                SCORING_VERSION,
                generatedAt
            ));
        }
        rankingSnapshotRepository.saveAll(snapshots);
        return new DailyRankingGenerationResult(snapshotDate, snapshots.size());
    }

    private StyleMetrics calculateMetrics(
        HairStyle hairStyle,
        List<Observation> observations,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd
    ) {
        int engagementCount = observations.stream()
            .mapToInt(Observation::getEngagementCount)
            .sum();
        long knownSentimentCount = observations.stream()
            .filter(observation -> observation.getSentiment() != ObservationSentiment.UNKNOWN)
            .count();
        long positiveCount = observations.stream()
            .filter(observation -> observation.getSentiment() == ObservationSentiment.POSITIVE)
            .count();
        double positiveRatio = knownSentimentCount == 0
            ? 0.5
            : (double) positiveCount / knownSentimentCount;
        long windowMillis = Duration.between(windowStart, windowEnd).toMillis();
        double recencyRatio = observations.stream()
            .mapToDouble(observation -> {
                long elapsed = Duration.between(windowStart, observation.getObservedAt()).toMillis();
                return Math.max(0, Math.min(1, (double) elapsed / windowMillis));
            })
            .average()
            .orElse(0);

        return new StyleMetrics(
            hairStyle,
            observations.size(),
            engagementCount,
            positiveRatio,
            recencyRatio
        );
    }

    private ScoredStyle score(StyleMetrics metrics, int maxMentions, double maxEngagementLog) {
        double volumeScore = (double) metrics.mentionCount() / maxMentions * 50;
        double engagementScore = maxEngagementLog == 0
            ? 0
            : Math.log1p(metrics.engagementCount()) / maxEngagementLog * 20;
        double sentimentScore = metrics.positiveRatio() * 20;
        double recencyScore = metrics.recencyRatio() * 10;
        return new ScoredStyle(
            metrics,
            volumeScore + engagementScore + sentimentScore + recencyScore
        );
    }

    private Map<String, Integer> findPreviousRanks(LocalDate snapshotDate) {
        return rankingSnapshotRepository
            .findLatestSnapshotDateBefore(RankingPeriod.DAILY, snapshotDate)
            .map(previousDate -> rankingSnapshotRepository
                .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, previousDate)
                .stream()
                .collect(Collectors.toMap(
                    snapshot -> snapshot.getHairStyle().getSlug(),
                    RankingSnapshot::getRank,
                    (first, ignored) -> first,
                    HashMap::new
                )))
            .orElseGet(HashMap::new);
    }

    private record StyleMetrics(
        HairStyle hairStyle,
        int mentionCount,
        int engagementCount,
        double positiveRatio,
        double recencyRatio
    ) {
    }

    private record ScoredStyle(StyleMetrics metrics, double rawScore) {
    }
}
