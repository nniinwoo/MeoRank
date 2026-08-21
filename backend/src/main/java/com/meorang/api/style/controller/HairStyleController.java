package com.meorang.api.style.controller;

import com.meorang.api.style.dto.HairStyleResponse;
import com.meorang.api.style.service.HairStyleService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/styles")
public class HairStyleController {

    private final HairStyleService hairStyleService;

    public HairStyleController(HairStyleService hairStyleService) {
        this.hairStyleService = hairStyleService;
    }

    @Operation(summary = "헤어스타일 목록 검색 및 필터")
    @GetMapping
    public List<HairStyleResponse> findAll(
        @RequestParam(required = false, defaultValue = "") String query,
        @RequestParam(required = false, defaultValue = "") String category,
        @RequestParam(required = false, defaultValue = "") String lengthType
    ) {
        return hairStyleService.findAll(query, category, lengthType);
    }

    @Operation(summary = "헤어스타일 상세 조회")
    @GetMapping("/{slug}")
    public HairStyleResponse findBySlug(@PathVariable String slug) {
        return hairStyleService.findBySlug(slug);
    }
}
