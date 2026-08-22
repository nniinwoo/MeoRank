package com.meorang.api.collection.keyword.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "search_keywords")
public class SearchKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "keyword_group_id", nullable = false)
    private SearchKeywordGroup keywordGroup;

    @Column(nullable = false, length = 120)
    private String keyword;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected SearchKeyword() {
    }

    public SearchKeyword(SearchKeywordGroup keywordGroup, String keyword) {
        this.keywordGroup = keywordGroup;
        this.keyword = keyword;
        this.enabled = true;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public SearchKeywordGroup getKeywordGroup() {
        return keywordGroup;
    }

    public String getKeyword() {
        return keyword;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
