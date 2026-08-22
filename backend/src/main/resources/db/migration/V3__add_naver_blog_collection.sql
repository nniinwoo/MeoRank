ALTER TABLE observations
    ADD COLUMN source_url VARCHAR(1000);

INSERT INTO data_sources (
    source_key,
    display_name,
    source_type,
    enabled,
    created_at,
    updated_at
)
SELECT
    'naver-blog',
    'NAVER Blog Search API',
    'NAVER',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM data_sources
    WHERE source_key = 'naver-blog'
);
