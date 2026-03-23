package com.smartblog.controller;

import java.util.Map;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smartblog.service.LikeService;

@RestController
@RequestMapping("/api/blogs/{blogId}/like")
public class LikeController {
  private final LikeService likes;

  public LikeController(LikeService likes) {
    this.likes = likes;
  }

  @PostMapping
  public Map<String, Object> toggle(@PathVariable Long blogId) {
    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    long count = likes.toggle(blogId, username);
    return Map.of("blogId", blogId, "likeCount", count);
  }
}

