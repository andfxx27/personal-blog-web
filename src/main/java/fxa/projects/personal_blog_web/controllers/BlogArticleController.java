package fxa.projects.personal_blog_web.controllers;

import fxa.projects.personal_blog_web.dto.*;
import fxa.projects.personal_blog_web.mapper.BlogArticleMapper;
import fxa.projects.personal_blog_web.services.BlogArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class BlogArticleController {
    private final BlogArticleService blogArticleService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private BasePaginatedResponseDto<BlogArticleResponseDto> getPaginatedResponseDto(int page, int size) {
        long totalBlogArticlesCount = blogArticleService.getTotalBlogArticlesCount();
        List<BlogArticle> pagedBlogArticles = blogArticleService.getBlogArticlesPaginated(page, size);
        List<BlogArticleResponseDto> responseDtoList = BlogArticleMapper.mapToResponseDtoList(pagedBlogArticles);

        return BasePaginatedResponseDto.<BlogArticleResponseDto>builder()
                .responseDtoList(responseDtoList)
                .currentPage(page)
                .pageSize(size)
                .totalPages((long) Math.ceil((double) totalBlogArticlesCount / size))
                .totalItems(totalBlogArticlesCount)
                .build();
    }

    @GetMapping("/")
    public String showHomePage(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {
        model.addAttribute("blogArticlePaginatedResponseDto", getPaginatedResponseDto(page, size));
        return "guest-home";
    }

    @GetMapping("/blog-article/{blogArticleId}")
    public String showDetailBlogArticlePage(@PathVariable Long blogArticleId, Model model) {
        boolean exists = blogArticleService.checkIfBlogArticleExists(blogArticleId);
        if (!exists) {
            return "redirect:/404";
        }

        BlogArticle article = blogArticleService.getBlogArticleById(blogArticleId);
        BlogArticleResponseDto responseDto = BlogArticleMapper.mapToResponseDto(article);

        model.addAttribute("blogArticleResponseDto", responseDto);

        return "guest-detail-blog-article";
    }

    @GetMapping("/admin-home")
    public String showAdminHomePage(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {
        model.addAttribute("blogArticlePaginatedResponseDto", getPaginatedResponseDto(page, size));
        return "admin-home";
    }

    @GetMapping("/admin-create-blog-article")
    public String showAdminCreateBlogArticlePage(Model model) {
        model.addAttribute("blogArticleCreateRequestDto", new BlogArticleCreateRequestDto());
        return "admin-create-blog-article";
    }

    @PostMapping("/admin-create-blog-article")
    public String adminCreateBlogArticle(
            @Validated @ModelAttribute BlogArticleCreateRequestDto requestDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "admin-create-blog-article";
        }

        BlogArticle createdBlogArticle = blogArticleService.createBlogArticle(requestDto);
        if (createdBlogArticle == null) {
            model.addAttribute("toastTimestamp", formatter.format(LocalDateTime.now()));
            model.addAttribute("adminCreateBlogArticleFailedMessage", "Blog article could not be created.");
            return "admin-create-blog-article";
        }

        redirectAttributes.addFlashAttribute("createdBlogArticle", createdBlogArticle);
        redirectAttributes.addFlashAttribute("toastTimestamp", formatter.format(LocalDateTime.now()));
        redirectAttributes.addFlashAttribute(
                "adminCreateBlogArticleSuccessMessage",
                "Blog article with id " + createdBlogArticle.getId() + " created successfully.");

        return "redirect:/admin-home";
    }

    @GetMapping("/admin-edit-blog-article/{blogArticleId}")
    public String showAdminEditBlogArticlePage(@PathVariable Long blogArticleId, Model model) {
        boolean exists = blogArticleService.checkIfBlogArticleExists(blogArticleId);
        if (!exists) {
            return "redirect:/404";
        }

        BlogArticle article = blogArticleService.getBlogArticleById(blogArticleId);
        BlogArticleEditRequestDto requestDto = BlogArticleMapper.mapToEditRequestDto(article);

        model.addAttribute("blogArticleEditRequestDto", requestDto);

        return "admin-edit-blog-article";
    }

    @PatchMapping("/admin-edit-blog-article/{blogArticleId}")
    public String adminEditBlogArticle(
            @PathVariable Long blogArticleId,
            @Validated @ModelAttribute BlogArticleEditRequestDto requestDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin-edit-blog-article";
        }

        boolean exists = blogArticleService.checkIfBlogArticleExists(blogArticleId);
        if (!exists) {
            return "redirect:/404";
        }

        BlogArticle editedBlogArticle = blogArticleService.editBlogArticle(requestDto);

        redirectAttributes.addFlashAttribute("editedBlogArticle", editedBlogArticle);
        redirectAttributes.addFlashAttribute("toastTimestamp", formatter.format(LocalDateTime.now()));
        redirectAttributes.addFlashAttribute(
                "adminEditBlogArticleSuccessMessage",
                "Blog article with id " + editedBlogArticle.getId() + " updated successfully.");

        return "redirect:/admin-home";
    }
}
