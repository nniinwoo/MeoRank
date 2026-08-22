package com.meorang.api.ranking.domain;

import com.meorang.api.style.domain.HairStyle;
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
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "ranking_snapshots",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_ranking_style_period_date",
            columnNames = {"hair_style_id", "period", "snapshot_date"}
        ),
        @UniqueConstraint(
            name = "uk_ranking_period_date_rank",
            columnNames = {"period", "snapshot_date", "rank_number"}
        )
    }
)
public class RankingSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hair_style_id", nullable = false)
    private HairStyle hairStyle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RankingPeriod period;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "rank_number", nullable = false)
    private int rank;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "rank_change", nullable = false)
    private int rankChange;

    @Column(name = "mention_count", nullable = false)
    private int mentionCount;

    @Column(name = "positive_ratio", nullable = false, precision = 5, scale = 4)
    private BigDecimal positiveRatio;

    @Column(name = "trend_interest", precision = 14, scale = 5)
    private BigDecimal trendInterest;

    @Column(name = "trend_growth_rate", precision = 14, scale = 5)
    private BigDecimal trendGrowthRate;

    @Column(name = "scoring_version", nullable = false, length = 40)
    private String scoringVersion;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected RankingSnapshot() {
    }

    public RankingSnapshot(
        HairStyle hairStyle,
        RankingPeriod period,
        LocalDate snapshotDate,
        int rank,
        BigDecimal score,
        int rankChange,
        int mentionCount,
        BigDecimal positiveRatio,
        String scoringVersion,
        OffsetDateTime createdAt
    ) {
        this.hairStyle = hairStyle;
        this.period = period;
        this.snapshotDate = snapshotDate;
        this.rank = rank;
        this.score = score;
        this.rankChange = rankChange;
        this.mentionCount = mentionCount;
        this.positiveRatio = positiveRatio;
        this.scoringVersion = scoringVersion;
        this.createdAt = createdAt;
    }

    public RankingSnapshot(
        HairStyle hairStyle,
        RankingPeriod period,
        LocalDate snapshotDate,
        int rank,
        BigDecimal score,
        int rankChange,
        int mentionCount,
        BigDecimal positiveRatio,
        BigDecimal trendInterest,
        BigDecimal trendGrowthRate,
        String scoringVersion,
        OffsetDateTime createdAt
    ) {
        this(
            hairStyle,
            period,
            snapshotDate,
            rank,
            score,
            rankChange,
            mentionCount,
            positiveRatio,
            scoringVersion,
            createdAt
        );
        this.trendInterest = trendInterest;
        this.trendGrowthRate = trendGrowthRate;
    }
    public HairStyle getHairStyle() {
        return hairStyle;
    }

    public RankingPeriod getPeriod() {
        return period;
    }

    public LocalDate getSnapshotDate() {
        return snapshotDate;
    }

    public int getRank() {
        return rank;
    }

    public BigDecimal getScore() {
        return score;
    }

    public int getRankChange() {
        return rankChange;
    }

    public int getMentionCount() {
        return mentionCount;
    }

    public BigDecimal getPositiveRatio() {
        return positiveRatio;
    }

    public BigDecimal getTrendInterest() {
        return trendInterest;
    }

    public BigDecimal getTrendGrowthRate() {
        return trendGrowthRate;
    }

    public String getScoringVersion() {
        return scoringVersion;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}

