package com.smartblog.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smartblog.dto.comment.CommentCreateRequest;
import com.smartblog.dto.comment.CommentResponse;
import com.smartblog.service.CommentService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/blogs/{blogId}/comments")
@Validated
public class CommentController {
  private final CommentService comments;

  public CommentController(CommentService comments) {
    this.comments = comments;
  }

  @GetMapping
  public Page<CommentResponse> list(
      @PathVariable Long blogId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return comments.list(blogId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
  }

  @PostMapping
  public CommentResponse add(@PathVariable Long blogId, @Valid @RequestBody CommentCreateRequest req) {
    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    return comments.add(blogId, req, username);
  }
}

