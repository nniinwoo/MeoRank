package com.meorang.api.ranking.controller;

import com.meorang.api.ranking.dto.RankingResponse;
import com.meorang.api.ranking.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rankings")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Operation(summary = "최신 기간별 헤어 랭킹 조회")
    @GetMapping
    public RankingResponse findLatest(
        @RequestParam(required = false, defaultValue = "daily") String period
    ) {
        return rankingService.findLatest(period);
    }
}

