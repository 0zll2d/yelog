package dev.yelog.article.service;

import dev.yelog.article.dto.request.ArticleCreateRequest;
import dev.yelog.article.dto.request.ArticleUpdateRequest;
import dev.yelog.article.dto.response.ArticleResponse;
import dev.yelog.article.entity.Article;
import dev.yelog.article.repository.ArticleRepository;
import dev.yelog.common.Snowflake;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final Snowflake snowflake = new Snowflake();

    @Transactional
    public ArticleResponse create(long blogId, long writerId, ArticleCreateRequest request) {
        Article article = new Article(
                snowflake.nextId(), request.title(), request.content(), blogId, writerId
        );
        return ArticleResponse.from(articleRepository.save(article));
    }

    @Transactional(readOnly = true)
    public ArticleResponse read(long blogId, long articleId) {
        return ArticleResponse.from(findArticle(blogId, articleId));
    }

    @Transactional
    public ArticleResponse update(long blogId, long articleId, long writerId, ArticleUpdateRequest request) {
        Article article = findArticleByWriter(blogId, articleId, writerId);
        article.update(request.title(), request.content());
        return ArticleResponse.from(article);
    }

    @Transactional
    public void delete(long blogId, long articleId, long writerId) {
        articleRepository.delete(findArticleByWriter(blogId, articleId, writerId));
    }

    private Article findArticleByWriter(long blogId, long articleId, long writerId) {
        Article article = findArticle(blogId, articleId);
        if (article.getWriterId() != writerId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "게시글 작성자만 수정하거나 삭제할 수 있습니다.");
        }
        return article;
    }

    private Article findArticle(long blogId, long articleId) {
        return articleRepository.findByBlogIdAndArticleId(blogId, articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글을 찾을 수 없습니다."));
    }
}
