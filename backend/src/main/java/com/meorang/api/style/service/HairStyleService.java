package com.meorang.api.style.service;

import com.meorang.api.common.error.NotFoundException;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.dto.HairStyleResponse;
import com.meorang.api.style.repository.HairStyleRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HairStyleService {

    private final HairStyleRepository hairStyleRepository;

    public HairStyleService(HairStyleRepository hairStyleRepository) {
        this.hairStyleRepository = hairStyleRepository;
    }

    public List<HairStyleResponse> findAll(String query, String category, String lengthType) {
        String normalizedQuery = normalize(query);
        String normalizedCategory = normalize(category);
        String normalizedLengthType = normalize(lengthType);

        return hairStyleRepository.findAllByOrderByNameAsc().stream()
            .filter(style -> matchesQuery(style, normalizedQuery))
            .filter(style -> matchesExact(style.getCategory(), normalizedCategory))
            .filter(style -> matchesExact(style.getLengthType(), normalizedLengthType))
            .map(HairStyleResponse::from)
            .toList();
    }

    private boolean matchesQuery(HairStyle style, String query) {
        return query.isBlank()
            || normalize(style.getName()).contains(query)
            || style.getTags().stream().anyMatch(tag -> normalize(tag).contains(query));
    }

    private boolean matchesExact(String value, String filter) {
        return filter.isBlank() || normalize(value).equals(filter);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public HairStyleResponse findBySlug(String slug) {
        return hairStyleRepository.findBySlug(slug)
            .map(HairStyleResponse::from)
            .orElseThrow(() -> new NotFoundException("헤어스타일을 찾을 수 없습니다: " + slug));
    }
}
