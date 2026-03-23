package com.smartblog.dto.comment;

import java.time.Instant;

public class CommentResponse {
  private Long id;
  private Long blogId;
  private String username;
  private String content;
  private Instant createdAt;

  public CommentResponse() {}

  public CommentResponse(Long id, Long blogId, String username, String content, Instant createdAt) {
    this.id = id;
    this.blogId = blogId;
    this.username = username;
    this.content = content;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getBlogId() {
    return blogId;
  }

  public void setBlogId(Long blogId) {
    this.blogId = blogId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }
}

