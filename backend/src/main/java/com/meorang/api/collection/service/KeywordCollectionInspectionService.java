package com.meorang.api.collection.service;

import com.meorang.api.collection.dto.CollectionInspectionResponse.RunSummary;
import com.meorang.api.collection.dto.KeywordCollectionInspectionResponse;
import com.meorang.api.collection.dto.KeywordCollectionInspectionResponse.KeywordBlogResultSummary;
import com.meorang.api.collection.dto.KeywordCollectionInspectionResponse.KeywordGroupSummary;
import com.meorang.api.collection.dto.KeywordCollectionInspectionResponse.SearchTrendSummary;
import com.meorang.api.collection.keyword.blog.KeywordBlogResultRepository;
import com.meorang.api.collection.keyword.domain.SearchKeyword;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordRepository;
import com.meorang.api.collection.keyword.trend.SearchTrendPoint;
import com.meorang.api.collection.keyword.trend.SearchTrendPointRepository;
import com.meorang.api.collection.keyword.trend.SearcherGender;
import com.meorang.api.collection.naver.NaverKeywordBlogCollectionService;
import com.meorang.api.collection.naver.NaverSearchTrendCollectionService;
import com.meorang.api.collection.repository.CollectionRunRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class KeywordCollectionInspectionService {

    private final SearchKeywordGroupRepository groupRepository;
    private final SearchKeywordRepository keywordRepository;
    private final KeywordBlogResultRepository blogResultRepository;
    private final SearchTrendPointRepository trendPointRepository;
    private final CollectionRunRepository runRepository;

    public KeywordCollectionInspectionService(
        SearchKeywordGroupRepository groupRepository,
        SearchKeywordRepository keywordRepository,
        KeywordBlogResultRepository blogResultRepository,
        SearchTrendPointRepository trendPointRepository,
        CollectionRunRepository runRepository
    ) {
        this.groupRepository = groupRepository;
        this.keywordRepository = keywordRepository;
        this.blogResultRepository = blogResultRepository;
        this.trendPointRepository = trendPointRepository;
        this.runRepository = runRepository;
    }

    public KeywordCollectionInspectionResponse inspect(int limit) {
        List<SearchKeywordGroup> groups = groupRepository
            .findAllByEnabledTrueOrderByAudienceAscDisplayNameAsc();
        List<SearchTrendPoint> points = trendPointRepository
            .findAllBySearcherGenderOrderByPeriodStartDesc(SearcherGender.ALL);

        List<KeywordGroupSummary> keywordGroups = groups.stream()
            .map(group -> KeywordGroupSummary.from(
                group,
                blogResultRepository.countByKeywordGroup(group),
                keywordRepository.findByKeywordGroupAndEnabledTrueOrderByKeywordAsc(group)
                    .stream()
                    .map(SearchKeyword::getKeyword)
                    .toList()
            ))
            .toList();
        List<KeywordBlogResultSummary> blogResults = blogResultRepository
            .findAllByOrderByPublishedOnDescIdDesc(PageRequest.of(0, limit))
            .stream()
            .map(KeywordBlogResultSummary::from)
            .toList();
        List<SearchTrendSummary> trends = groups.stream()
            .map(group -> summarizeTrend(group, points))
            .toList();

        return new KeywordCollectionInspectionResponse(
            groups.size(),
            blogResultRepository.count(),
            trendPointRepository.count(),
            latestRun(NaverKeywordBlogCollectionService.SOURCE_KEY),
            latestRun(NaverSearchTrendCollectionService.SOURCE_KEY),
            keywordGroups,
            blogResults,
            trends
        );
    }

    private RunSummary latestRun(String sourceKey) {
        return runRepository.findFirstByDataSourceSourceKeyOrderByStartedAtDesc(sourceKey)
            .map(RunSummary::from)
            .orElse(null);
    }

    private SearchTrendSummary summarizeTrend(
        SearchKeywordGroup group,
        List<SearchTrendPoint> allPoints
    ) {
        List<SearchTrendPoint> points = allPoints.stream()
            .filter(point -> point.getKeywordGroup().getId().equals(group.getId()))
            .filter(point -> point.getNormalizedRatio() != null)
            .toList();
        if (points.isEmpty()) {
            return new SearchTrendSummary(
                group.getGroupKey(), group.getDisplayName(), group.getAudience(),
                group.getPurpose(), null, null, null, null, null
            );
        }

        SearchTrendPoint latest = points.getFirst();
        LocalDate latestDate = latest.getPeriodStart();
        LocalDate currentStart = latestDate.withDayOfMonth(1);
        LocalDate previousStart = currentStart.minusMonths(1);
        int comparableDay = Math.min(
            latestDate.getDayOfMonth(),
            YearMonth.from(previousStart).lengthOfMonth()
        );
        LocalDate previousEnd = previousStart.withDayOfMonth(comparableDay);
        BigDecimal currentAverage = average(points, currentStart, latestDate);
        BigDecimal previousAverage = average(points, previousStart, previousEnd);
        BigDecimal growthRate = previousAverage == null
            || previousAverage.signum() == 0
            || currentAverage == null
            ? null
            : currentAverage.subtract(previousAverage)
                .multiply(BigDecimal.valueOf(100))
                .divide(previousAverage, 2, RoundingMode.HALF_UP);

        return new SearchTrendSummary(
            group.getGroupKey(),
            group.getDisplayName(),
            group.getAudience(),
            group.getPurpose(),
            latestDate,
            latest.getNormalizedRatio().setScale(2, RoundingMode.HALF_UP),
            currentAverage,
            previousAverage,
            growthRate
        );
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
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }
}
