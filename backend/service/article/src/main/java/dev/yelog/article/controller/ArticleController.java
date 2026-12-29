package dev.yelog.article.controller;

import java.net.URI;

import dev.yelog.article.dto.request.ArticleCreateRequest;
import dev.yelog.article.dto.request.ArticleUpdateRequest;
import dev.yelog.article.dto.response.ArticleResponse;
import dev.yelog.article.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/blogs/{blogId}/articles")
public class ArticleController {

    private final ArticleService articleService;

    // sandbox 전용. 인증 도입 시 로그인한 사용자의 ID로 대체한다.
    private static final String WRITER_ID_HEADER = "X-Writer-Id";

    @PostMapping
    public ResponseEntity<ArticleResponse> create(
            @PathVariable long blogId,
            @RequestHeader(WRITER_ID_HEADER) long writerId,
            @RequestBody ArticleCreateRequest request
    ) {
        ArticleResponse article = articleService.create(blogId, writerId, request);
        URI location = URI.create("/v1/blogs/" + blogId + "/articles/" + article.articleId());
        return ResponseEntity.created(location).body(article);
    }

    @GetMapping("/{articleId}")
    public ArticleResponse read(@PathVariable long blogId, @PathVariable long articleId) {
        return articleService.read(blogId, articleId);
    }

    @PutMapping("/{articleId}")
    public ArticleResponse update(
            @PathVariable long blogId,
            @PathVariable long articleId,
            @RequestHeader(WRITER_ID_HEADER) long writerId,
            @RequestBody ArticleUpdateRequest request
    ) {
        return articleService.update(blogId, articleId, writerId, request);
    }

    @DeleteMapping("/{articleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable long blogId,
            @PathVariable long articleId,
            @RequestHeader(WRITER_ID_HEADER) long writerId
    ) {
        articleService.delete(blogId, articleId, writerId);
    }
}
