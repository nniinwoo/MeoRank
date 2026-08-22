package com.meorang.api.collection.keyword.trend;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.service.CollectionIngestionException;
import com.meorang.api.collection.service.CollectionResult;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchTrendPersistenceService {

    private final CollectionRunRepository runRepository;
    private final SearchKeywordGroupRepository groupRepository;
    private final SearchTrendPointRepository pointRepository;

    public SearchTrendPersistenceService(
        CollectionRunRepository runRepository,
        SearchKeywordGroupRepository groupRepository,
        SearchTrendPointRepository pointRepository
    ) {
        this.runRepository = runRepository;
        this.groupRepository = groupRepository;
        this.pointRepository = pointRepository;
    }

    @Transactional
    public CollectionResult persist(
        Long runId,
        LocalDate startDate,
        LocalDate endDate,
        List<CollectedSearchTrendPoint> collected
    ) {
        CollectionRun run = runRepository.findById(runId)
            .orElseThrow(() -> new CollectionIngestionException(
                "수집 실행 이력을 찾을 수 없습니다."
            ));
        if (run.getStatus() != CollectionRunStatus.RUNNING) {
            throw new CollectionIngestionException("실행 중인 수집만 저장할 수 있습니다.");
        }
        if (collected == null) {
            throw new CollectionIngestionException("검색어 트렌드 결과가 null입니다.");
        }

        Set<String> identities = new HashSet<>();
        List<SearchTrendPoint> points = new ArrayList<>();
        int duplicateCount = 0;
        for (int index = 0; index < collected.size(); index++) {
            CollectedSearchTrendPoint item = collected.get(index);
            validate(item, index, startDate, endDate);
            int itemIndex = index;
            SearchKeywordGroup group = groupRepository.findByGroupKey(
                item.keywordGroupKey().strip()
            ).orElseThrow(() -> validationError(
                itemIndex, "등록되지 않은 키워드 그룹입니다."
            ));
            String identity = group.getId() + "|" + item.periodStart() + "|"
                + item.timeUnit() + "|" + item.searcherGender();
            if (!identities.add(identity)
                || pointRepository
                    .existsByKeywordGroupAndPeriodStartAndTimeUnitAndSearcherGender(
                        group,
                        item.periodStart(),
                        item.timeUnit(),
                        item.searcherGender()
                    )) {
                duplicateCount++;
                continue;
            }
            points.add(new SearchTrendPoint(
                run,
                group,
                item.periodStart(),
                item.timeUnit(),
                item.searcherGender(),
                item.rawRatio(),
                item.anchorRatio(),
                item.normalizedRatio()
            ));
        }

        pointRepository.saveAll(points);
        pointRepository.flush();
        run.complete(collected.size(), points.size(), duplicateCount);
        return CollectionResult.from(run, false);
    }

    private void validate(
        CollectedSearchTrendPoint item,
        int index,
        LocalDate startDate,
        LocalDate endDate
    ) {
        if (item == null) {
            throw validationError(index, "항목이 null입니다.");
        }
        if (item.keywordGroupKey() == null || item.keywordGroupKey().isBlank()
            || item.keywordGroupKey().strip().length() > 80) {
            throw validationError(index, "키워드 그룹 키가 올바르지 않습니다.");
        }
        if (item.periodStart() == null
            || item.periodStart().isBefore(startDate)
            || item.periodStart().isAfter(endDate)) {
            throw validationError(index, "기간 값이 수집 기간을 벗어났습니다.");
        }
        if (item.timeUnit() == null || item.searcherGender() == null) {
            throw validationError(index, "시간 단위와 검색자 성별은 필수입니다.");
        }
        validateRatio(item.rawRatio(), false, index);
        validateRatio(item.anchorRatio(), true, index);
        validateRatio(item.normalizedRatio(), true, index);
    }

    private void validateRatio(
        java.math.BigDecimal ratio,
        boolean nullable,
        int index
    ) {
        if (ratio == null) {
            if (!nullable) {
                throw validationError(index, "원본 비율은 필수입니다.");
            }
            return;
        }
        if (ratio.signum() < 0 || ratio.precision() - ratio.scale() > 7) {
            throw validationError(index, "비율 값이 올바르지 않습니다.");
        }
    }

    private CollectionIngestionException validationError(int index, String reason) {
        return new CollectionIngestionException(
            "트렌드 수집 결과 " + (index + 1) + "번째 항목이 유효하지 않습니다: "
                + reason
        );
    }
}
