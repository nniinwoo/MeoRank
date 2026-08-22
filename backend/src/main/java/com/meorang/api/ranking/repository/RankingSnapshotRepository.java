package com.meorang.api.ranking.repository;

import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RankingSnapshotRepository extends JpaRepository<RankingSnapshot, Long> {

    @Query("select max(r.snapshotDate) from RankingSnapshot r where r.period = :period")
    Optional<LocalDate> findLatestSnapshotDate(@Param("period") RankingPeriod period);

    @Query("""
        select max(r.snapshotDate)
        from RankingSnapshot r
        where r.period = :period and r.snapshotDate < :beforeDate
        """)
    Optional<LocalDate> findLatestSnapshotDateBefore(
        @Param("period") RankingPeriod period,
        @Param("beforeDate") LocalDate beforeDate
    );

    @Query("""
        select max(r.snapshotDate)
        from RankingSnapshot r
        where r.period = :period
          and r.snapshotDate < :beforeDate
          and r.scoringVersion = :scoringVersion
        """)
    Optional<LocalDate> findLatestSnapshotDateBeforeByScoringVersion(
        @Param("period") RankingPeriod period,
        @Param("beforeDate") LocalDate beforeDate,
        @Param("scoringVersion") String scoringVersion
    );

    List<RankingSnapshot> findByPeriodAndScoringVersion(
        RankingPeriod period,
        String scoringVersion
    );
    @EntityGraph(attributePaths = "hairStyle")
    List<RankingSnapshot> findByPeriodAndSnapshotDateOrderByRankAsc(
        RankingPeriod period,
        LocalDate snapshotDate
    );
}

