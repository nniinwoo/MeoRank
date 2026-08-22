package com.meorang.api.collection.keyword.trend;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "search_trend_points")
public class SearchTrendPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_run_id", nullable = false)
    private CollectionRun collectionRun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "keyword_group_id", nullable = false)
    private SearchKeywordGroup keywordGroup;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_unit", nullable = false, length = 10)
    private TrendTimeUnit timeUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "searcher_gender", nullable = false, length = 10)
    private SearcherGender searcherGender;

    @Column(name = "raw_ratio", nullable = false, precision = 12, scale = 5)
    private BigDecimal rawRatio;

    @Column(name = "anchor_ratio", precision = 12, scale = 5)
    private BigDecimal anchorRatio;

    @Column(name = "normalized_ratio", precision = 12, scale = 5)
    private BigDecimal normalizedRatio;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected SearchTrendPoint() {
    }

    public SearchTrendPoint(
        CollectionRun collectionRun,
        SearchKeywordGroup keywordGroup,
        LocalDate periodStart,
        TrendTimeUnit timeUnit,
        SearcherGender searcherGender,
        BigDecimal rawRatio,
        BigDecimal anchorRatio,
        BigDecimal normalizedRatio
    ) {
        this.collectionRun = collectionRun;
        this.keywordGroup = keywordGroup;
        this.periodStart = periodStart;
        this.timeUnit = timeUnit;
        this.searcherGender = searcherGender;
        this.rawRatio = rawRatio;
        this.anchorRatio = anchorRatio;
        this.normalizedRatio = normalizedRatio;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public SearchKeywordGroup getKeywordGroup() {
        return keywordGroup;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public TrendTimeUnit getTimeUnit() {
        return timeUnit;
    }

    public SearcherGender getSearcherGender() {
        return searcherGender;
    }

    public BigDecimal getRawRatio() {
        return rawRatio;
    }

    public BigDecimal getAnchorRatio() {
        return anchorRatio;
    }

    public BigDecimal getNormalizedRatio() {
        return normalizedRatio;
    }
}
