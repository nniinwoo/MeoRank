package com.meorang.api.ranking.service;

import com.meorang.api.common.error.NotFoundException;
import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.ranking.dto.HairRankingResponse;
import com.meorang.api.ranking.dto.RankingResponse;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RankingService {

    private final RankingSnapshotRepository rankingSnapshotRepository;

    public RankingService(RankingSnapshotRepository rankingSnapshotRepository) {
        this.rankingSnapshotRepository = rankingSnapshotRepository;
    }

    public RankingResponse findLatest(String periodValue) {
        RankingPeriod period = RankingPeriod.from(periodValue);
        LocalDate snapshotDate = rankingSnapshotRepository.findLatestSnapshotDate(period)
            .orElseThrow(() -> new NotFoundException("아직 생성된 랭킹이 없습니다."));

        List<RankingSnapshot> snapshots = rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(period, snapshotDate);
        if (snapshots.isEmpty()) {
            throw new NotFoundException("아직 생성된 랭킹이 없습니다.");
        }

        RankingSnapshot metadata = snapshots.get(0);
        List<HairRankingResponse> rankings = snapshots.stream()
            .map(HairRankingResponse::from)
            .toList();

        return new RankingResponse(
            period.toApiValue(),
            snapshotDate,
            metadata.getScoringVersion(),
            metadata.getCreatedAt(),
            false,
            rankings
        );
    }
}

