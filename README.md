# personal-blog-web

Simple Web based personal blog app

## How to use

1. Clone the repo to your local machine
2. Run using an IDE (e.g. IntelliJ IDEA), or build into an executable .jar using tools such as Maven -
   `mvn clean install`
3. The website is accessible by default at `http://localhost:8080`
4. List of URI:
    1. `/` → Guest home page
    2. `/blog-article/{blogArticleId}` → Blog article detail page
    3. `/admin-home` → Admin home page
    4. `/admin-create-blog-article` → Admin create blog article page
    5. `//admin-edit-blog-article/{blogArticleId}` → Admin edit blog article page
5. List of functions:
    1. Overview of all blog articles written and its details (guest)
    2. Create & edit blog article (admin)

## Tech Stacks

- Standard Java Library (JDK 25)
- Spring Boot v4.0.6 with the following dependencies:
    - spring-boot-starter-webmvc
    - spring-boot-starter-thymeleaf
    - spring-boot-starter-security → To apply spring security (admin login functionality)
    - spring-boot-starter-validation → To apply class field validation
    - bootstrap & webjars-locator-lite → To apply bootstrap styling across thymeleaf template files
    - lombok → To enhance class related functionality (getter, setter, constructor, etc.)

## Project Idea

Ideas taken from roadmap.sh [personal-blog-web](https://roadmap.sh/projects/personal-blog) project