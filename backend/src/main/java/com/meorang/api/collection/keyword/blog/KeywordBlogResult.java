package com.meorang.api.collection.keyword.blog;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "keyword_blog_results")
public class KeywordBlogResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_run_id", nullable = false)
    private CollectionRun collectionRun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "keyword_group_id", nullable = false)
    private SearchKeywordGroup keywordGroup;

    @Column(name = "external_id", nullable = false, length = 160)
    private String externalId;

    @Column(name = "matched_keyword", nullable = false, length = 120)
    private String matchedKeyword;

    @Column(name = "published_on", nullable = false)
    private LocalDate publishedOn;

    @Column(name = "content_text", nullable = false, length = 2000)
    private String contentText;

    @Column(name = "content_fingerprint", nullable = false, length = 64)
    private String contentFingerprint;

    @Column(name = "source_url", nullable = false, length = 1000)
    private String sourceUrl;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected KeywordBlogResult() {
    }

    public KeywordBlogResult(
        CollectionRun collectionRun,
        SearchKeywordGroup keywordGroup,
        String externalId,
        String matchedKeyword,
        LocalDate publishedOn,
        String contentText,
        String contentFingerprint,
        String sourceUrl
    ) {
        this.collectionRun = collectionRun;
        this.keywordGroup = keywordGroup;
        this.externalId = externalId;
        this.matchedKeyword = matchedKeyword;
        this.publishedOn = publishedOn;
        this.contentText = contentText;
        this.contentFingerprint = contentFingerprint;
        this.sourceUrl = sourceUrl;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public SearchKeywordGroup getKeywordGroup() {
        return keywordGroup;
    }

    public String getMatchedKeyword() {
        return matchedKeyword;
    }

    public LocalDate getPublishedOn() {
        return publishedOn;
    }

    public String getContentText() {
        return contentText;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
