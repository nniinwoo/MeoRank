package com.meorang.api.style.dto;

import com.meorang.api.style.domain.HairStyle;
import java.util.List;

public record HairStyleResponse(
    Long id,
    String slug,
    String name,
    String category,
    String lengthType,
    String description,
    String maintenanceLevel,
    String tone,
    List<String> tags
) {
    public static HairStyleResponse from(HairStyle style) {
        return new HairStyleResponse(
            style.getId(),
            style.getSlug(),
            style.getName(),
            style.getCategory(),
            style.getLengthType(),
            style.getDescription(),
            style.getMaintenanceLevel(),
            style.getTone(),
            style.getTags()
        );
    }
}

