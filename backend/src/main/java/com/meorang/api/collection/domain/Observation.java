package com.meorang.api.collection.domain;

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
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "observations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_observation_source_external",
            columnNames = {"data_source_id", "external_id"}
        ),
        @UniqueConstraint(
            name = "uk_observation_source_fingerprint",
            columnNames = {"data_source_id", "fingerprint"}
        )
    }
)
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "data_source_id", nullable = false)
    private DataSource dataSource;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_run_id", nullable = false)
    private CollectionRun collectionRun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hair_style_id", nullable = false)
    private HairStyle hairStyle;

    @Column(name = "external_id", nullable = false, length = 160)
    private String externalId;

    @Column(nullable = false, length = 64)
    private String fingerprint;

    @Column(name = "observed_at", nullable = false)
    private OffsetDateTime observedAt;

    @Column(name = "content_text", nullable = false, length = 2000)
    private String contentText;

    @Column(name = "source_url", length = 1000)
    private String sourceUrl;

    @Column(name = "engagement_count", nullable = false)
    private int engagementCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ObservationSentiment sentiment;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Observation() {
    }

    public Observation(
        DataSource dataSource,
        CollectionRun collectionRun,
        HairStyle hairStyle,
        String externalId,
        String fingerprint,
        OffsetDateTime observedAt,
        String contentText,
        String sourceUrl,
        int engagementCount,
        ObservationSentiment sentiment
    ) {
        this.dataSource = dataSource;
        this.collectionRun = collectionRun;
        this.hairStyle = hairStyle;
        this.externalId = externalId;
        this.fingerprint = fingerprint;
        this.observedAt = observedAt;
        this.contentText = contentText;
        this.sourceUrl = sourceUrl;
        this.engagementCount = engagementCount;
        this.sentiment = sentiment;
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public HairStyle getHairStyle() {
        return hairStyle;
    }

    public OffsetDateTime getObservedAt() {
        return observedAt;
    }

    public String getContentText() {
        return contentText;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public int getEngagementCount() {
        return engagementCount;
    }

    public ObservationSentiment getSentiment() {
        return sentiment;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
