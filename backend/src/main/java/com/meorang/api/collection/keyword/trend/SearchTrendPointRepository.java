package com.meorang.api.collection.keyword.trend;

import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchTrendPointRepository extends JpaRepository<SearchTrendPoint, Long> {

    boolean existsByKeywordGroupAndPeriodStartAndTimeUnitAndSearcherGender(
        SearchKeywordGroup keywordGroup,
        LocalDate periodStart,
        TrendTimeUnit timeUnit,
        SearcherGender searcherGender
    );

    @EntityGraph(attributePaths = {"keywordGroup", "keywordGroup.hairStyle"})
    List<SearchTrendPoint> findByPeriodStartBetweenAndTimeUnitAndSearcherGenderOrderByPeriodStartAsc(
        LocalDate startDate,
        LocalDate endDate,
        TrendTimeUnit timeUnit,
        SearcherGender searcherGender
    );

    @EntityGraph(attributePaths = {"keywordGroup", "keywordGroup.hairStyle"})
    List<SearchTrendPoint> findAllBySearcherGenderOrderByPeriodStartDesc(
        SearcherGender searcherGender
    );
}
