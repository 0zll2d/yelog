package dev.yelog.article.entity;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "article")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Article {

    @Id
    @Column(name = "article_id")
    private Long articleId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "blog_id", nullable = false, updatable = false)
    private Long blogId;   // 샤드 키

    @Column(name = "writer_id", nullable = false, updatable = false)
    private Long writerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "modified_at", nullable = false)
    private Instant modifiedAt;

    public Article(long articleId, String title, String content, long blogId, long writerId) {
        this.articleId = articleId;
        this.title = title;
        this.content = content;
        this.blogId = blogId;
        this.writerId = writerId;
        this.createdAt = currentTime();
        this.modifiedAt = createdAt;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        this.modifiedAt = currentTime();
    }

    private static Instant currentTime() {
        // PostgreSQL TIMESTAMPTZ의 저장 정밀도에 맞춘다.
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
