package com.meorang.api.collection.naver;

import com.meorang.api.collection.keyword.domain.SearchKeyword;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordRepository;
import com.meorang.api.collection.keyword.trend.CollectedSearchTrendPoint;
import com.meorang.api.collection.keyword.trend.SearcherGender;
import com.meorang.api.collection.keyword.trend.TrendTimeUnit;
import com.meorang.api.common.error.BadRequestException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class NaverSearchTrendCollector {

    private static final int CANDIDATES_PER_BATCH = 4;
    private static final int MAX_KEYWORDS_PER_GROUP = 20;

    private final NaverSearchTrendClient client;
    private final NaverSearchTrendProperties properties;
    private final SearchKeywordGroupRepository groupRepository;
    private final SearchKeywordRepository keywordRepository;

    public NaverSearchTrendCollector(
        NaverSearchTrendClient client,
        NaverSearchTrendProperties properties,
        SearchKeywordGroupRepository groupRepository,
        SearchKeywordRepository keywordRepository
    ) {
        this.client = client;
        this.properties = properties;
        this.groupRepository = groupRepository;
        this.keywordRepository = keywordRepository;
    }

    public List<CollectedSearchTrendPoint> collect(
        LocalDate startDate,
        LocalDate endDate
    ) {
        properties.validate();
        SearchKeywordGroup anchor = groupRepository
            .findFirstByEnabledTrueAndAnchorGroupTrue()
            .orElseThrow(() -> new BadRequestException(
                "검색어 트렌드 비교 기준 키워드가 없습니다."
            ));
        List<SearchKeywordGroup> candidates = groupRepository
            .findAllByEnabledTrueOrderByAudienceAscDisplayNameAsc()
            .stream()
            .filter(group -> !group.isAnchorGroup())
            .toList();

        List<CollectedSearchTrendPoint> collected = new ArrayList<>();
        if (candidates.isEmpty()) {
            collectBatch(anchor, List.of(), startDate, endDate, true, collected);
            return collected;
        }

        for (int index = 0; index < candidates.size(); index += CANDIDATES_PER_BATCH) {
            List<SearchKeywordGroup> batch = candidates.subList(
                index,
                Math.min(index + CANDIDATES_PER_BATCH, candidates.size())
            );
            collectBatch(anchor, batch, startDate, endDate, index == 0, collected);
        }
        return collected;
    }

    private void collectBatch(
        SearchKeywordGroup anchor,
        List<SearchKeywordGroup> candidates,
        LocalDate startDate,
        LocalDate endDate,
        boolean includeAnchorPoints,
        List<CollectedSearchTrendPoint> collected
    ) {
        List<SearchKeywordGroup> requestGroups = new ArrayList<>();
        requestGroups.add(anchor);
        requestGroups.addAll(candidates);
        NaverSearchTrendRequest request = new NaverSearchTrendRequest(
            startDate,
            endDate,
            "date",
            requestGroups.stream().map(this::toRequestGroup).toList()
        );
        Map<String, NaverSearchTrendResponse.Result> results = client.search(request)
            .resultsOrEmpty()
            .stream()
            .collect(Collectors.toMap(
                NaverSearchTrendResponse.Result::title,
                Function.identity(),
                (first, ignored) -> first
            ));
        NaverSearchTrendResponse.Result anchorResult = results.get(anchor.getGroupKey());
        if (anchorResult == null) {
            throw new BadRequestException(
                "네이버 검색어 트렌드 API가 기준 키워드 결과를 반환하지 않았습니다."
            );
        }
        Map<LocalDate, BigDecimal> anchorRatios = validatedData(
            anchorResult, startDate, endDate
        );
        if (includeAnchorPoints) {
            anchorRatios.forEach((period, ratio) -> collected.add(
                new CollectedSearchTrendPoint(
                    anchor.getGroupKey(),
                    period,
                    TrendTimeUnit.DAY,
                    SearcherGender.ALL,
                    ratio,
                    ratio,
                    ratio.signum() == 0 ? null : BigDecimal.valueOf(100)
                )
            ));
        }

        for (SearchKeywordGroup candidate : candidates) {
            NaverSearchTrendResponse.Result candidateResult = results.get(
                candidate.getGroupKey()
            );
            if (candidateResult == null) {
                throw new BadRequestException(
                    "네이버 검색어 트렌드 API가 일부 키워드 결과를 반환하지 않았습니다."
                );
            }
            Map<LocalDate, BigDecimal> candidateRatios = validatedData(
                candidateResult, startDate, endDate
            );
            candidateRatios.forEach((period, rawRatio) -> {
                BigDecimal anchorRatio = anchorRatios.get(period);
                BigDecimal normalized = anchorRatio == null || anchorRatio.signum() == 0
                    ? null
                    : rawRatio.multiply(BigDecimal.valueOf(100))
                        .divide(anchorRatio, 5, RoundingMode.HALF_UP);
                collected.add(new CollectedSearchTrendPoint(
                    candidate.getGroupKey(),
                    period,
                    TrendTimeUnit.DAY,
                    SearcherGender.ALL,
                    rawRatio,
                    anchorRatio,
                    normalized
                ));
            });
        }
    }

    private NaverSearchTrendRequest.KeywordGroup toRequestGroup(SearchKeywordGroup group) {
        List<String> terms = keywordRepository
            .findByKeywordGroupAndEnabledTrueOrderByKeywordAsc(group)
            .stream()
            .map(SearchKeyword::getKeyword)
            .toList();
        if (terms.isEmpty()) {
            throw new BadRequestException("검색어가 없는 키워드 그룹이 있습니다.");
        }
        if (terms.size() > MAX_KEYWORDS_PER_GROUP) {
            throw new BadRequestException(
                "한 키워드 그룹은 검색어를 20개까지만 사용할 수 있습니다."
            );
        }
        return new NaverSearchTrendRequest.KeywordGroup(group.getGroupKey(), terms);
    }

    private Map<LocalDate, BigDecimal> validatedData(
        NaverSearchTrendResponse.Result result,
        LocalDate startDate,
        LocalDate endDate
    ) {
        Map<LocalDate, BigDecimal> values = new HashMap<>();
        for (NaverSearchTrendResponse.DataPoint point : result.dataOrEmpty()) {
            if (point == null || point.period() == null || point.ratio() == null) {
                throw new BadRequestException(
                    "네이버 검색어 트렌드 API가 비어 있는 추이 항목을 반환했습니다."
                );
            }
            if (point.period().isBefore(startDate) || point.period().isAfter(endDate)) {
                throw new BadRequestException(
                    "네이버 검색어 트렌드 API가 요청 기간 밖의 값을 반환했습니다."
                );
            }
            if (point.ratio().signum() < 0 || point.ratio().compareTo(
                BigDecimal.valueOf(100)
            ) > 0) {
                throw new BadRequestException(
                    "네이버 검색어 트렌드 API가 올바르지 않은 비율을 반환했습니다."
                );
            }
            values.put(point.period(), point.ratio());
        }
        return values;
    }
}
