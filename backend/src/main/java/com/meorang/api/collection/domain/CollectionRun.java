package com.meorang.api.collection.domain;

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
    name = "collection_runs",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_collection_run_source_key",
        columnNames = {"data_source_id", "run_key"}
    )
)
public class CollectionRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "data_source_id", nullable = false)
    private DataSource dataSource;

    @Column(name = "run_key", nullable = false, length = 120)
    private String runKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CollectionRunStatus status;

    @Column(name = "window_start", nullable = false)
    private OffsetDateTime windowStart;

    @Column(name = "window_end", nullable = false)
    private OffsetDateTime windowEnd;

    @Column(name = "fetched_count", nullable = false)
    private int fetchedCount;

    @Column(name = "inserted_count", nullable = false)
    private int insertedCount;

    @Column(name = "duplicate_count", nullable = false)
    private int duplicateCount;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    protected CollectionRun() {
    }

    public CollectionRun(
        DataSource dataSource,
        String runKey,
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd
    ) {
        this.dataSource = dataSource;
        this.runKey = runKey;
        this.status = CollectionRunStatus.RUNNING;
        this.windowStart = windowStart;
        this.windowEnd = windowEnd;
        this.startedAt = OffsetDateTime.now();
    }

    public void complete(int fetchedCount, int insertedCount, int duplicateCount) {
        this.status = CollectionRunStatus.COMPLETED;
        this.fetchedCount = fetchedCount;
        this.insertedCount = insertedCount;
        this.duplicateCount = duplicateCount;
        this.finishedAt = OffsetDateTime.now();
        this.errorMessage = null;
    }

    public void fail(int fetchedCount, String safeMessage) {
        this.status = CollectionRunStatus.FAILED;
        this.fetchedCount = fetchedCount;
        this.insertedCount = 0;
        this.duplicateCount = 0;
        this.finishedAt = OffsetDateTime.now();
        this.errorMessage = safeMessage;
    }

    public Long getId() {
        return id;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public String getRunKey() {
        return runKey;
    }

    public CollectionRunStatus getStatus() {
        return status;
    }

    public OffsetDateTime getWindowStart() {
        return windowStart;
    }

    public OffsetDateTime getWindowEnd() {
        return windowEnd;
    }

    public int getFetchedCount() {
        return fetchedCount;
    }

    public int getInsertedCount() {
        return insertedCount;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
