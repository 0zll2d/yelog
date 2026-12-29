CREATE TABLE article (
    article_id  BIGINT       PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    content     TEXT         NOT NULL,
    blog_id     BIGINT       NOT NULL,
    writer_id   BIGINT       NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    modified_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
