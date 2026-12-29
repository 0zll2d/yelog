package dev.yelog.article.repository;

import java.util.Optional;

import dev.yelog.article.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findByBlogIdAndArticleId(long blogId, long articleId);
}
