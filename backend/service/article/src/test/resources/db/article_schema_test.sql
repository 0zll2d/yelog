BEGIN;

DO $$
DECLARE
    saved article.article%ROWTYPE;
BEGIN
    INSERT INTO article.article (article_id, title, content, blog_id, writer_id)
    VALUES (-1, repeat('가', 100), repeat('글', 5000), 1, 2)
    RETURNING * INTO saved;

    IF saved.created_at IS NULL OR saved.modified_at IS NULL OR length(saved.content) <> 5000 THEN
        RAISE EXCEPTION '본문 또는 기본 시각 저장 실패';
    END IF;

    BEGIN
        UPDATE article.article SET title = repeat('가', 101) WHERE article_id = -1;
        RAISE EXCEPTION '제목 100자 제한 누락';
    EXCEPTION WHEN string_data_right_truncation THEN
        NULL;
    END;

    BEGIN
        UPDATE article.article SET blog_id = NULL WHERE article_id = -1;
        RAISE EXCEPTION '블로그 ID 필수 제약 누락';
    EXCEPTION WHEN not_null_violation THEN
        NULL;
    END;
END $$;

ROLLBACK;
