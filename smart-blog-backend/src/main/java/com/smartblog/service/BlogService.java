package com.smartblog.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartblog.dto.blog.BlogCreateRequest;
import com.smartblog.dto.blog.BlogResponse;
import com.smartblog.dto.blog.BlogUpdateRequest;
import com.smartblog.exception.ApiException;
import com.smartblog.model.Blog;
import com.smartblog.model.Category;
import com.smartblog.model.Tag;
import com.smartblog.model.User;
import com.smartblog.model.UserReadingHistory;
import com.smartblog.repository.BlogRepository;
import com.smartblog.repository.CategoryRepository;
import com.smartblog.repository.TagRepository;
import com.smartblog.repository.UserReadingHistoryRepository;
import com.smartblog.repository.UserRepository;

@Service
public class BlogService {
  private final BlogRepository blogs;
  private final UserRepository users;
  private final CategoryRepository categories;
  private final TagRepository tags;
  private final UserReadingHistoryRepository history;
  private final AiService ai;

  public BlogService(
      BlogRepository blogs,
      UserRepository users,
      CategoryRepository categories,
      TagRepository tags,
      UserReadingHistoryRepository history,
      AiService ai) {
    this.blogs = blogs;
    this.users = users;
    this.categories = categories;
    this.tags = tags;
    this.history = history;
    this.ai = ai;
  }

  @Transactional
  public BlogResponse create(BlogCreateRequest req, String authorUsername) {
    User author =
        users.findByUsername(authorUsername).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

    Blog b = new Blog();
    b.setAuthor(author);
    b.setTitle(req.getTitle());
    b.setContent(req.getContent());
    b.setSummary(req.getSummary() != null ? req.getSummary() : ai.generateSummary(req.getContent()));

    if (req.getCategory() != null && !req.getCategory().isBlank()) {
      Category c =
          categories
              .findByNameIgnoreCase(req.getCategory().trim())
              .orElseGet(
                  () -> {
                    Category nc = new Category();
                    nc.setName(req.getCategory().trim());
                    return categories.save(nc);
                  });
      b.setCategory(c);
    }

    Set<String> normalizedTags = ai.normalizeTags(req.getTags());
    if (!normalizedTags.isEmpty()) {
      Set<Tag> tagEntities = new HashSet<>();
      for (String t : normalizedTags) {
        Tag tag =
            tags
                .findByNameIgnoreCase(t)
                .orElseGet(
                    () -> {
                      Tag nt = new Tag();
                      nt.setName(t);
                      return tags.save(nt);
                    });
        tagEntities.add(tag);
      }
      b.setTags(tagEntities);
    }

    Blog saved = blogs.save(b);
    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public Page<BlogResponse> list(String q, String category, String tag, Pageable pageable) {
    return blogs.search(blankToNull(q), blankToNull(category), blankToNull(tag), pageable).map(this::toResponse);
  }

  @Transactional
  public BlogResponse getAndTrackView(Long blogId, String viewerUsernameOrNull) {
    Blog b = blogs.findById(blogId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blog not found"));
    b.setViews(b.getViews() + 1);
    b.setLastViewedAt(Instant.now());

    if (viewerUsernameOrNull != null) {
      User u = users.findByUsername(viewerUsernameOrNull).orElse(null);
      if (u != null) {
        UserReadingHistory h =
            history.findByUserIdAndBlogId(u.getId(), b.getId()).orElseGet(UserReadingHistory::new);
        h.setUser(u);
        h.setBlog(b);
        h.setViewCount(h.getViewCount() + 1);
        h.setLastReadAt(Instant.now());
        history.save(h);
      }
    }

    return toResponse(b);
  }

  @Transactional
  public BlogResponse update(Long blogId, BlogUpdateRequest req, String username, boolean isAdmin) {
    Blog b = blogs.findById(blogId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blog not found"));
    if (!isAdmin && !b.getAuthor().getUsername().equals(username)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "You cannot edit this blog");
    }

    if (req.getTitle() != null) b.setTitle(req.getTitle());
    if (req.getContent() != null) b.setContent(req.getContent());
    if (req.getSummary() != null) b.setSummary(req.getSummary());

    if (req.getCategory() != null) {
      if (req.getCategory().isBlank()) {
        b.setCategory(null);
      } else {
        Category c =
            categories
                .findByNameIgnoreCase(req.getCategory().trim())
                .orElseGet(
                    () -> {
                      Category nc = new Category();
                      nc.setName(req.getCategory().trim());
                      return categories.save(nc);
                    });
        b.setCategory(c);
      }
    }

    if (req.getTags() != null) {
      Set<String> normalized = ai.normalizeTags(req.getTags());
      Set<Tag> tagEntities = new HashSet<>();
      for (String t : normalized) {
        Tag tag =
            tags
                .findByNameIgnoreCase(t)
                .orElseGet(
                    () -> {
                      Tag nt = new Tag();
                      nt.setName(t);
                      return tags.save(nt);
                    });
        tagEntities.add(tag);
      }
      b.setTags(tagEntities);
    }

    return toResponse(b);
  }

  @Transactional
  public void delete(Long blogId, String username, boolean isAdmin) {
    Blog b = blogs.findById(blogId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blog not found"));
    if (!isAdmin && !b.getAuthor().getUsername().equals(username)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "You cannot delete this blog");
    }
    blogs.delete(b);
  }

  public BlogResponse toResponse(Blog b) {
    Set<String> tagNames = b.getTags().stream().map(Tag::getName).collect(java.util.stream.Collectors.toSet());
    String category = b.getCategory() == null ? null : b.getCategory().getName();
    int readingTime = estimateReadingTimeMinutes(b.getContent());
    return new BlogResponse(
        b.getId(),
        b.getTitle(),
        b.getSummary(),
        b.getContent(),
        b.getAuthor().getUsername(),
        category,
        tagNames,
        b.getViews(),
        b.getLikeCount(),
        b.getCommentCount(),
        readingTime,
        b.getCreatedAt(),
        b.getUpdatedAt());
  }

  private int estimateReadingTimeMinutes(String content) {
    if (content == null || content.isBlank()) return 1;
    int words = content.trim().split("\\s+").length;
    int minutes = (int) Math.ceil(words / 200.0);
    return Math.max(1, minutes);
  }

  private String blankToNull(String s) {
    if (s == null) return null;
    String t = s.trim();
    return t.isBlank() ? null : t;
  }
}

