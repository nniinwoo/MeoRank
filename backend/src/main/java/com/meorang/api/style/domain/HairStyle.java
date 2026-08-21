package com.meorang.api.style.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "hair_styles")
public class HairStyle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(name = "length_type", nullable = false, length = 30)
    private String lengthType;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "maintenance_level", nullable = false, length = 20)
    private String maintenanceLevel;

    @Column(nullable = false, length = 30)
    private String tone;

    @Column(nullable = false, length = 255)
    private String tags;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected HairStyle() {
    }

    public HairStyle(
        String slug,
        String name,
        String category,
        String lengthType,
        String description,
        String maintenanceLevel,
        String tone,
        List<String> tags
    ) {
        this.slug = slug;
        this.name = name;
        this.category = category;
        this.lengthType = lengthType;
        this.description = description;
        this.maintenanceLevel = maintenanceLevel;
        this.tone = tone;
        this.tags = String.join(",", tags);
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getLengthType() {
        return lengthType;
    }

    public String getDescription() {
        return description;
    }

    public String getMaintenanceLevel() {
        return maintenanceLevel;
    }

    public String getTone() {
        return tone;
    }

    public List<String> getTags() {
        return Arrays.stream(tags.split(","))
            .map(String::trim)
            .filter(tag -> !tag.isBlank())
            .toList();
    }
}

