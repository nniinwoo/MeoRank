ALTER TABLE ranking_snapshots
    ADD COLUMN trend_interest DECIMAL(14, 5);

ALTER TABLE ranking_snapshots
    ADD COLUMN trend_growth_rate DECIMAL(14, 5);

ALTER TABLE keyword_blog_results
    ADD COLUMN content_fingerprint VARCHAR(64);

UPDATE keyword_blog_results
SET content_fingerprint = RIGHT(external_id, 64)
WHERE content_fingerprint IS NULL;

ALTER TABLE keyword_blog_results
    ALTER COLUMN content_fingerprint SET NOT NULL;

ALTER TABLE keyword_blog_results
    ADD CONSTRAINT uk_keyword_blog_group_fingerprint
        UNIQUE (keyword_group_id, content_fingerprint);
