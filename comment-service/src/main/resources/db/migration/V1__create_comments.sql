CREATE TABLE comments (
    id UUID PRIMARY KEY,
    post_id VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    content VARCHAR(5000) NOT NULL,
    status VARCHAR(20) NOT NULL,
    moderation_reason VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_comments_post_id ON comments(post_id);
