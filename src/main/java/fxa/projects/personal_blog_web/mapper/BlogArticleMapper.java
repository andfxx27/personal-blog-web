package fxa.projects.personal_blog_web.mapper;

import fxa.projects.personal_blog_web.dto.BlogArticle;
import fxa.projects.personal_blog_web.dto.BlogArticleCreateRequestDto;
import fxa.projects.personal_blog_web.dto.BlogArticleEditRequestDto;
import fxa.projects.personal_blog_web.dto.BlogArticleResponseDto;

import java.util.List;
import java.util.Optional;

public class BlogArticleMapper {
    public static BlogArticleEditRequestDto mapToEditRequestDto(BlogArticle article) {
        return Optional.ofNullable(article)
                .map(blogArticle -> BlogArticleEditRequestDto.builder()
                        .id(blogArticle.getId())
                        .title(blogArticle.getTitle())
                        .content(blogArticle.getContent())
                        .createdDate(blogArticle.getCreatedDate())
                        .build())
                .orElse(null);
    }

    public static BlogArticleResponseDto mapToResponseDto(BlogArticle article) {
        return Optional.ofNullable(article)
                .map(blogArticle -> BlogArticleResponseDto.builder()
                        .id(blogArticle.getId())
                        .title(blogArticle.getTitle())
                        .content(blogArticle.getContent())
                        .createdDate(blogArticle.getCreatedDate())
                        .build())
                .orElse(null);
    }

    public static List<BlogArticleResponseDto> mapToResponseDtoList(List<BlogArticle> articles) {
        return articles.stream().map(BlogArticleMapper::mapToResponseDto).toList();
    }

    public static BlogArticle mapToBlogArticle(BlogArticleCreateRequestDto requestDto) {
        return Optional.ofNullable(requestDto)
                .map(blogArticleEditRequestDto -> BlogArticle.builder()
                        .title(blogArticleEditRequestDto.getTitle())
                        .content(blogArticleEditRequestDto.getContent())
                        .build())
                .orElse(null);
    }

    public static BlogArticle mapToBlogArticle(BlogArticleEditRequestDto requestDto) {
        return Optional.ofNullable(requestDto)
                .map(blogArticleEditRequestDto -> BlogArticle.builder()
                        .id(blogArticleEditRequestDto.getId())
                        .title(blogArticleEditRequestDto.getTitle())
                        .content(blogArticleEditRequestDto.getContent())
                        .createdDate(blogArticleEditRequestDto.getCreatedDate())
                        .build())
                .orElse(null);
    }
}
