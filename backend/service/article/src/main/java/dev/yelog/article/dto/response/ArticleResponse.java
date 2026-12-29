package dev.yelog.article.dto.response;

import java.time.Instant;

import dev.yelog.article.entity.Article;

public record ArticleResponse(
        Long articleId,
        String title,
        String content,
        Long blogId,
        Long writerId,
        Instant createdAt,
        Instant modifiedAt
) {
    public static ArticleResponse from(Article article) {
        return new ArticleResponse(
                article.getArticleId(),
                article.getTitle(),
                article.getContent(),
                article.getBlogId(),
                article.getWriterId(),
                article.getCreatedAt(),
                article.getModifiedAt()
        );
    }
}
