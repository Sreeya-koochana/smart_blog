package com.smartblog.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smartblog.dto.blog.BlogCreateRequest;
import com.smartblog.dto.blog.BlogResponse;
import com.smartblog.dto.blog.BlogUpdateRequest;
import com.smartblog.service.BlogService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/blogs")
@Validated
public class BlogController {
  private final BlogService blogs;

  public BlogController(BlogService blogs) {
    this.blogs = blogs;
  }

  @GetMapping
  public Page<BlogResponse> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String tag,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "latest") String sort) {

    Sort s =
        switch (sort) {
          case "mostLiked" -> Sort.by(Sort.Direction.DESC, "likeCount");
          case "mostViewed" -> Sort.by(Sort.Direction.DESC, "views");
          default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

    return blogs.list(q, category, tag, PageRequest.of(page, size, s));
  }

  @GetMapping("/{id}")
  public BlogResponse get(@PathVariable Long id) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
        ? auth.getName()
        : null;
    return blogs.getAndTrackView(id, username);
  }

  @PostMapping
  public BlogResponse create(@Valid @RequestBody BlogCreateRequest req) {
    return blogs.create(req, SecurityContextHolder.getContext().getAuthentication().getName());
  }

  @PutMapping("/{id}")
  public BlogResponse update(@PathVariable Long id, @Valid @RequestBody BlogUpdateRequest req) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    boolean isAdmin = hasRole(auth, "ROLE_ADMIN");
    return blogs.update(id, req, auth.getName(), isAdmin);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    boolean isAdmin = hasRole(auth, "ROLE_ADMIN");
    blogs.delete(id, auth.getName(), isAdmin);
  }

  private boolean hasRole(Authentication auth, String role) {
    if (auth == null) return false;
    for (GrantedAuthority ga : auth.getAuthorities()) {
      if (role.equals(ga.getAuthority())) return true;
    }
    return false;
  }
}

