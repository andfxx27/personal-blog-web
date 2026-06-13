package fxa.projects.personal_blog_web.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class BlogArticleResponseDto {
    private long id;
    private String title;
    private String content;
    private String createdDate;
}
