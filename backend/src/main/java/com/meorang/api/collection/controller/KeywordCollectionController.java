package com.meorang.api.collection.controller;

import com.meorang.api.collection.dto.KeywordCollectionInspectionResponse;
import com.meorang.api.collection.service.KeywordCollectionInspectionService;
import com.meorang.api.common.error.BadRequestException;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collections/naver-keywords")
@ConditionalOnProperty(
    name = "app.collection.inspection-enabled",
    havingValue = "true"
)
public class KeywordCollectionController {

    private final KeywordCollectionInspectionService inspectionService;

    public KeywordCollectionController(
        KeywordCollectionInspectionService inspectionService
    ) {
        this.inspectionService = inspectionService;
    }

    @Operation(summary = "키워드 사전·블로그 결과·검색어 트렌드 확인")
    @GetMapping
    public KeywordCollectionInspectionResponse inspect(
        @RequestParam(defaultValue = "50") int limit
    ) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit은 1 이상 100 이하여야 합니다.");
        }
        return inspectionService.inspect(limit);
    }
}
