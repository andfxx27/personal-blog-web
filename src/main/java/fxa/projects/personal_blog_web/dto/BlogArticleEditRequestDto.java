package fxa.projects.personal_blog_web.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class BlogArticleEditRequestDto {
    private long id;

    @Size(min = 10, max = 50, message = "Title must be between 10 and 50 characters")
    private String title;

    @Size(min = 10, max = 255, message = "Content must be between 10 and 255 characters")
    private String content;

    private String createdDate;
}
