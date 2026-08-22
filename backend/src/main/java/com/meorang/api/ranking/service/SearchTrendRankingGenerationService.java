package com.meorang.api.ranking.service;

import com.meorang.api.collection.keyword.domain.KeywordPurpose;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.trend.SearchTrendPoint;
import com.meorang.api.collection.keyword.trend.SearchTrendPointRepository;
import com.meorang.api.collection.keyword.trend.SearcherGender;
import com.meorang.api.collection.keyword.trend.TrendTimeUnit;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import com.meorang.api.style.domain.HairStyle;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchTrendRankingGenerationService {

    public static final String SCORING_VERSION = "DAILY_V2";
    private static final String DEMO_SCORING_VERSION = "DEMO_SEED_V1";
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final BigDecimal NEUTRAL_RATIO = new BigDecimal("0.5000");

    private final SearchKeywordGroupRepository groupRepository;
    private final SearchTrendPointRepository trendPointRepository;
    private final RankingSnapshotRepository rankingSnapshotRepository;

    public SearchTrendRankingGenerationService(
        SearchKeywordGroupRepository groupRepository,
        SearchTrendPointRepository trendPointRepository,
        RankingSnapshotRepository rankingSnapshotRepository
    ) {
        this.groupRepository = groupRepository;
        this.trendPointRepository = trendPointRepository;
        this.rankingSnapshotRepository = rankingSnapshotRepository;
    }

    @Transactional
    public DailyRankingGenerationResult generate(LocalDate snapshotDate) {
        validateDate(snapshotDate);
        LocalDate currentStart = snapshotDate.withDayOfMonth(1);
        LocalDate previousStart = currentStart.minusMonths(1);
        int comparableDay = Math.min(
            snapshotDate.getDayOfMonth(),
            YearMonth.from(previousStart).lengthOfMonth()
        );
        LocalDate previousEnd = previousStart.withDayOfMonth(comparableDay);

        List<SearchTrendPoint> points = trendPointRepository
            .findByPeriodStartBetweenAndTimeUnitAndSearcherGenderOrderByPeriodStartAsc(
                previousStart,
                snapshotDate,
                TrendTimeUnit.DAY,
                SearcherGender.ALL
            );
        List<TrendMetrics> metrics = groupRepository
            .findByEnabledTrueAndPurposeOrderByDisplayNameAsc(KeywordPurpose.STYLE)
            .stream()
            .filter(group -> group.getHairStyle() != null)
            .map(group -> metricsFor(
                group,
                points,
                currentStart,
                snapshotDate,
                previousStart,
                previousEnd
            ))
            .filter(Objects::nonNull)
            .toList();
        if (metrics.isEmpty()) {
            throw new BadRequestException(
                "해당 날짜에 랭킹을 생성할 스타일 검색 관심도가 없습니다."
            );
        }

        BigDecimal maxInterest = metrics.stream()
            .map(TrendMetrics::currentInterest)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
        List<ScoredTrendStyle> scoredStyles = metrics.stream()
            .map(metric -> score(metric, maxInterest))
            .sorted(
                Comparator.comparingDouble(ScoredTrendStyle::score).reversed()
                    .thenComparing(
                        style -> style.metrics().currentInterest(),
                        Comparator.reverseOrder()
                    )
                    .thenComparing(style -> style.metrics().hairStyle().getName())
            )
            .toList();

        Map<String, Integer> previousRanks = findPreviousRanks(snapshotDate);
        removeDemoDailySnapshots();
        replaceSnapshotDate(snapshotDate);

        OffsetDateTime generatedAt = OffsetDateTime.now(SEOUL);
        List<RankingSnapshot> snapshots = new ArrayList<>();
        for (int index = 0; index < scoredStyles.size(); index++) {
            ScoredTrendStyle scored = scoredStyles.get(index);
            TrendMetrics metric = scored.metrics();
            int rank = index + 1;
            int rankChange = previousRanks.containsKey(metric.hairStyle().getSlug())
                ? previousRanks.get(metric.hairStyle().getSlug()) - rank
                : 0;
            snapshots.add(new RankingSnapshot(
                metric.hairStyle(),
                RankingPeriod.DAILY,
                snapshotDate,
                rank,
                BigDecimal.valueOf(scored.score()).setScale(2, RoundingMode.HALF_UP),
                rankChange,
                0,
                NEUTRAL_RATIO,
                metric.currentInterest().setScale(5, RoundingMode.HALF_UP),
                metric.growthRate() == null
                    ? null
                    : metric.growthRate().setScale(5, RoundingMode.HALF_UP),
                SCORING_VERSION,
                generatedAt
            ));
        }
        rankingSnapshotRepository.saveAll(snapshots);
        return new DailyRankingGenerationResult(snapshotDate, snapshots.size());
    }

    private TrendMetrics metricsFor(
        SearchKeywordGroup group,
        List<SearchTrendPoint> points,
        LocalDate currentStart,
        LocalDate currentEnd,
        LocalDate previousStart,
        LocalDate previousEnd
    ) {
        List<SearchTrendPoint> groupPoints = points.stream()
            .filter(point -> point.getKeywordGroup().getId().equals(group.getId()))
            .filter(point -> point.getNormalizedRatio() != null)
            .toList();
        BigDecimal current = average(groupPoints, currentStart, currentEnd);
        if (current == null) {
            return null;
        }
        BigDecimal previous = average(groupPoints, previousStart, previousEnd);
        BigDecimal growth = previous == null || previous.signum() == 0
            ? null
            : current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 10, RoundingMode.HALF_UP);
        return new TrendMetrics(group.getHairStyle(), current, growth);
    }

    private BigDecimal average(
        List<SearchTrendPoint> points,
        LocalDate startDate,
        LocalDate endDate
    ) {
        List<BigDecimal> values = points.stream()
            .filter(point -> !point.getPeriodStart().isBefore(startDate))
            .filter(point -> !point.getPeriodStart().isAfter(endDate))
            .map(SearchTrendPoint::getNormalizedRatio)
            .toList();
        if (values.isEmpty()) {
            return null;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 10, RoundingMode.HALF_UP);
    }

    private ScoredTrendStyle score(TrendMetrics metrics, BigDecimal maxInterest) {
        double interestScore = maxInterest.signum() == 0
            ? 0
            : metrics.currentInterest().divide(maxInterest, 10, RoundingMode.HALF_UP)
                .doubleValue() * 80;
        double growth = metrics.growthRate() == null
            ? 0
            : metrics.growthRate().doubleValue();
        double boundedGrowth = Math.max(-100, Math.min(100, growth));
        double momentumScore = boundedGrowth / 100 * 20;
        double total = Math.max(0, Math.min(100, interestScore + momentumScore));
        return new ScoredTrendStyle(metrics, total);
    }

    private Map<String, Integer> findPreviousRanks(LocalDate snapshotDate) {
        return rankingSnapshotRepository
            .findLatestSnapshotDateBeforeByScoringVersion(
                RankingPeriod.DAILY,
                snapshotDate,
                SCORING_VERSION
            )
            .map(previousDate -> rankingSnapshotRepository
                .findByPeriodAndSnapshotDateOrderByRankAsc(
                    RankingPeriod.DAILY,
                    previousDate
                )
                .stream()
                .filter(snapshot -> SCORING_VERSION.equals(snapshot.getScoringVersion()))
                .collect(Collectors.toMap(
                    snapshot -> snapshot.getHairStyle().getSlug(),
                    RankingSnapshot::getRank,
                    (first, ignored) -> first,
                    HashMap::new
                )))
            .orElseGet(HashMap::new);
    }

    private void removeDemoDailySnapshots() {
        List<RankingSnapshot> demoSnapshots = rankingSnapshotRepository
            .findByPeriodAndScoringVersion(
                RankingPeriod.DAILY,
                DEMO_SCORING_VERSION
            );
        if (!demoSnapshots.isEmpty()) {
            rankingSnapshotRepository.deleteAll(demoSnapshots);
            rankingSnapshotRepository.flush();
        }
    }

    private void replaceSnapshotDate(LocalDate snapshotDate) {
        List<RankingSnapshot> existing = rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(
                RankingPeriod.DAILY,
                snapshotDate
            );
        if (!existing.isEmpty()) {
            rankingSnapshotRepository.deleteAll(existing);
            rankingSnapshotRepository.flush();
        }
    }

    private void validateDate(LocalDate snapshotDate) {
        if (snapshotDate == null) {
            throw new BadRequestException("랭킹 기준일은 필수입니다.");
        }
        if (snapshotDate.isAfter(LocalDate.now(SEOUL))) {
            throw new BadRequestException("미래 날짜의 랭킹은 생성할 수 없습니다.");
        }
    }

    private record TrendMetrics(
        HairStyle hairStyle,
        BigDecimal currentInterest,
        BigDecimal growthRate
    ) {
    }

    private record ScoredTrendStyle(TrendMetrics metrics, double score) {
    }
}
