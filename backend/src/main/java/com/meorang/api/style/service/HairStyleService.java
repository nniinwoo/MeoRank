package com.meorang.api.style.service;

import com.meorang.api.common.error.NotFoundException;
import com.meorang.api.style.dto.HairStyleResponse;
import com.meorang.api.style.repository.HairStyleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HairStyleService {

    private final HairStyleRepository hairStyleRepository;

    public HairStyleService(HairStyleRepository hairStyleRepository) {
        this.hairStyleRepository = hairStyleRepository;
    }

    public List<HairStyleResponse> findAll(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        return hairStyleRepository.findAllByOrderByNameAsc().stream()
            .filter(style -> normalizedQuery.isBlank()
                || style.getName().toLowerCase().contains(normalizedQuery)
                || style.getTags().stream().anyMatch(tag -> tag.toLowerCase().contains(normalizedQuery)))
            .map(HairStyleResponse::from)
            .toList();
    }

    public HairStyleResponse findBySlug(String slug) {
        return hairStyleRepository.findBySlug(slug)
            .map(HairStyleResponse::from)
            .orElseThrow(() -> new NotFoundException("헤어스타일을 찾을 수 없습니다: " + slug));
    }
}

