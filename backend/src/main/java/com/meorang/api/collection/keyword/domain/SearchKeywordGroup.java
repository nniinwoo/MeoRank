package com.meorang.api.collection.keyword.domain;

import com.meorang.api.style.domain.HairStyle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "search_keyword_groups")
public class SearchKeywordGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_key", nullable = false, unique = true, length = 80)
    private String groupKey;

    @Column(name = "display_name", nullable = false, length = 80)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KeywordAudience audience;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KeywordPurpose purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hair_style_id")
    private HairStyle hairStyle;

    @Column(name = "anchor_group", nullable = false)
    private boolean anchorGroup;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected SearchKeywordGroup() {
    }

    public SearchKeywordGroup(
        String groupKey,
        String displayName,
        KeywordAudience audience,
        KeywordPurpose purpose,
        HairStyle hairStyle,
        boolean anchorGroup
    ) {
        this.groupKey = groupKey;
        this.displayName = displayName;
        this.audience = audience;
        this.purpose = purpose;
        this.hairStyle = hairStyle;
        this.anchorGroup = anchorGroup;
        this.enabled = true;
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void applyCatalogDefinition(
        String newDisplayName,
        KeywordAudience newAudience,
        KeywordPurpose newPurpose,
        HairStyle linkedStyle,
        boolean anchor
    ) {
        if (Objects.equals(displayName, newDisplayName)
            && audience == newAudience
            && purpose == newPurpose
            && Objects.equals(hairStyle, linkedStyle)
            && anchorGroup == anchor) {
            return;
        }
        displayName = newDisplayName;
        audience = newAudience;
        purpose = newPurpose;
        hairStyle = linkedStyle;
        anchorGroup = anchor;
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getGroupKey() {
        return groupKey;
    }

    public String getDisplayName() {
        return displayName;
    }

    public KeywordAudience getAudience() {
        return audience;
    }

    public KeywordPurpose getPurpose() {
        return purpose;
    }

    public HairStyle getHairStyle() {
        return hairStyle;
    }

    public boolean isAnchorGroup() {
        return anchorGroup;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
