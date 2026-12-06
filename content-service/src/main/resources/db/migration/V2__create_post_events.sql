CREATE TABLE post_events (
    event_id UUID PRIMARY KEY,
    post_id BIGINT NOT NULL,
    version BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    title VARCHAR(255),
    body VARCHAR(10000),
    author VARCHAR(255),
    previous_title VARCHAR(255),
    previous_body VARCHAR(10000),
    previous_author VARCHAR(255),
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_post_events_post_version UNIQUE (post_id, version)
);

CREATE INDEX idx_post_events_post_id_version
    ON post_events(post_id, version);

INSERT INTO post_events (
    event_id,
    post_id,
    version,
    type,
    title,
    body,
    author,
    occurred_at
)
SELECT
    md5(random()::text || clock_timestamp()::text)::uuid,
    id,
    1,
    'CREATED',
    title,
    body,
    author,
    created_at
FROM posts;
