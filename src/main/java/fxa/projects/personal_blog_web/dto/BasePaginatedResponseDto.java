package fxa.projects.personal_blog_web.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class BasePaginatedResponseDto<T> {
    private List<T> responseDtoList;
    private int currentPage;
    private int pageSize;
    private long totalPages;
    private long totalItems;
}
