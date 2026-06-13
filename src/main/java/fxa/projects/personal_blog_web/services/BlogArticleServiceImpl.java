package fxa.projects.personal_blog_web.services;

import fxa.projects.personal_blog_web.dto.BlogArticle;
import fxa.projects.personal_blog_web.dto.BlogArticleCreateRequestDto;
import fxa.projects.personal_blog_web.dto.BlogArticleEditRequestDto;
import fxa.projects.personal_blog_web.mapper.BlogArticleMapper;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlogArticleServiceImpl implements BlogArticleService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Path blogArticlesBasePath = Paths.get("makedo-database/blog-articles");

    /**
     * Returns the next blog article id from `makedo-database/blog-articles` root directory scanning.
     * @return the next blog article id if present, otherwise 1
     */
    private long getNextBlogArticleId() {
        try (Stream<Path> stream = Files.walk(blogArticlesBasePath, 1)) {
            return stream.filter(Files::isDirectory)
                            .skip(1)
                            .mapToLong(dir ->
                                    Long.parseLong(Arrays.stream(dir.toString().split("/"))
                                            .toList()
                                            .getLast()))
                            .max()
                            .orElse(1)
                    + 1;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Create directory & file path based on provided blog article id.
     * @param blogArticleId the blog article id
     * @return the directory & file path
     */
    private BlogArticlePathInformation getBlogArticlePathInformationByBlogArticleId(long blogArticleId) {
        Path dirPath = blogArticlesBasePath.resolve(Long.toString(blogArticleId));
        Path filePath = dirPath.resolve("article.json");
        return BlogArticlePathInformation.builder()
                .dirPath(dirPath)
                .filePath(filePath)
                .build();
    }

    /**
     * Returns the total count of blog articles within the `makedo-database/blog-articles` root directory.
     * @return the total count of blog articles if present, otherwise 0
     */
    @Override
    public long getTotalBlogArticlesCount() {
        try (Stream<Path> stream = Files.walk(blogArticlesBasePath, 1)) {
            return stream.filter(Files::isDirectory).skip(1).count();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Create blog article within `makedo-database/blog-articles/{id}` root directory
     * @param requestDto the blog article create request dto
     * @return the created blog article
     */
    @Override
    public BlogArticle createBlogArticle(BlogArticleCreateRequestDto requestDto) {
        BlogArticle blogArticle = BlogArticleMapper.mapToBlogArticle(requestDto);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        blogArticle.setId(getNextBlogArticleId());
        blogArticle.setCreatedDate(formatter.format(now));

        BlogArticlePathInformation blogArticlePathInformation =
                getBlogArticlePathInformationByBlogArticleId(blogArticle.getId());

        try {
            Files.createDirectories(blogArticlePathInformation.getDirPath());
            objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValue(blogArticlePathInformation.getFilePath().toFile(), blogArticle);

            return blogArticle;
        } catch (IOException e) {
            log.error("Error while creating blog article {}", blogArticle, e);
            return null;
        }
    }

    /**
     * Get sorted blog articles from `makedo-database/blog-articles` root directory.
     * @return the sorted blog articles
     */
    private List<BlogArticle> getBlogArticles() {
        List<BlogArticle> blogArticles;

        try (Stream<Path> stream = Files.walk(blogArticlesBasePath, 1)) {
            blogArticles = stream.filter(Files::isDirectory)
                    .skip(1)
                    .map(dir -> objectMapper.readValue(
                            new File(dir.toString() + File.separator + "article.json"), BlogArticle.class))
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return blogArticles.stream()
                .sorted(Comparator.comparingLong(BlogArticle::getId))
                .toList();
    }

    /**
     * Get blog articles in a paginated fashion.
     * @param page the target page
     * @param pageSize the number of element(s) for each page
     * @return the paginated portion of the fetched blog articles
     */
    @Override
    public List<BlogArticle> getBlogArticlesPaginated(int page, int pageSize) {
        List<BlogArticle> blogArticles = getBlogArticles();

        int offset = (page - 1) * pageSize;

        return blogArticles.subList(offset, Math.min(offset + pageSize, blogArticles.size()));
    }

    /**
     * Get blog article by id.
     * @param blogArticleId the blog article id
     * @return the blog article specified by this id
     */
    @Override
    public BlogArticle getBlogArticleById(long blogArticleId) {
        BlogArticlePathInformation blogArticlePathInformation =
                getBlogArticlePathInformationByBlogArticleId(blogArticleId);
        return objectMapper.readValue(blogArticlePathInformation.filePath.toFile(), BlogArticle.class);
    }

    /**
     * Edit blog article.
     * @param requestDto the blog article edit request dto
     * @return the edited blog article
     */
    @Override
    public BlogArticle editBlogArticle(BlogArticleEditRequestDto requestDto) {
        BlogArticle blogArticle = BlogArticleMapper.mapToBlogArticle(requestDto);
        BlogArticlePathInformation blogArticlePathInformation =
                getBlogArticlePathInformationByBlogArticleId(requestDto.getId());
        objectMapper
                .writerWithDefaultPrettyPrinter()
                .writeValue(blogArticlePathInformation.getFilePath().toFile(), blogArticle);
        return blogArticle;
    }

    /**
     * Check if the blog article exists.
     * @param blogArticleId the blog article id to check for
     * @return true if the blog article exists, false otherwise
     */
    @Override
    public boolean checkIfBlogArticleExists(long blogArticleId) {
        BlogArticlePathInformation blogArticlePathInformation =
                getBlogArticlePathInformationByBlogArticleId(blogArticleId);
        return Files.exists(blogArticlePathInformation.getFilePath());
    }

    @Getter
    @Setter
    @Builder
    private static class BlogArticlePathInformation {
        private Path dirPath;
        private Path filePath;
    }
}
