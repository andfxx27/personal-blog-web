package fxa.projects.personal_blog_web.services;

import fxa.projects.personal_blog_web.dto.BlogArticle;
import fxa.projects.personal_blog_web.dto.BlogArticleCreateRequestDto;
import fxa.projects.personal_blog_web.dto.BlogArticleEditRequestDto;

import java.util.List;

public interface BlogArticleService {
    long getTotalBlogArticlesCount();

    BlogArticle createBlogArticle(BlogArticleCreateRequestDto requestDto);

    List<BlogArticle> getBlogArticlesPaginated(int page, int pageSize);

    BlogArticle getBlogArticleById(long blogArticleId);

    BlogArticle editBlogArticle(BlogArticleEditRequestDto requestDto);

    boolean checkIfBlogArticleExists(long blogArticleId);
}
