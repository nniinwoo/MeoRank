package com.meorang.api.collection.controller;

import com.meorang.api.collection.dto.CollectionInspectionResponse;
import com.meorang.api.collection.service.CollectionInspectionService;
import com.meorang.api.common.error.BadRequestException;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collections")
@ConditionalOnProperty(
    name = "app.collection.inspection-enabled",
    havingValue = "true"
)
public class CollectionInspectionController {

    private final CollectionInspectionService collectionInspectionService;

    public CollectionInspectionController(
        CollectionInspectionService collectionInspectionService
    ) {
        this.collectionInspectionService = collectionInspectionService;
    }

    @Operation(summary = "네이버 블로그 수집 현황과 최근 관측 데이터 조회")
    @GetMapping("/naver-blog")
    public CollectionInspectionResponse inspectNaverBlog(
        @RequestParam(defaultValue = "50") int limit
    ) {
        if (limit < 1 || limit > 100) {
            throw new BadRequestException("limit은 1 이상 100 이하여야 합니다.");
        }
        return collectionInspectionService.inspectNaverBlog(limit);
    }
}
