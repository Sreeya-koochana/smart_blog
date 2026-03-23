package com.smartblog.dto.blog;

import java.time.Instant;
import java.util.Set;

public class BlogResponse {
  private Long id;
  private String title;
  private String summary;
  private String content;
  private String authorUsername;
  private String category;
  private Set<String> tags;
  private long views;
  private long likeCount;
  private long commentCount;
  private int readingTimeMinutes;
  private Instant createdAt;
  private Instant updatedAt;

  public BlogResponse() {}

  public BlogResponse(
      Long id,
      String title,
      String summary,
      String content,
      String authorUsername,
      String category,
      Set<String> tags,
      long views,
      long likeCount,
      long commentCount,
      int readingTimeMinutes,
      Instant createdAt,
      Instant updatedAt) {
    this.id = id;
    this.title = title;
    this.summary = summary;
    this.content = content;
    this.authorUsername = authorUsername;
    this.category = category;
    this.tags = tags;
    this.views = views;
    this.likeCount = likeCount;
    this.commentCount = commentCount;
    this.readingTimeMinutes = readingTimeMinutes;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getSummary() {
    return summary;
  }

  public void setSummary(String summary) {
    this.summary = summary;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public String getAuthorUsername() {
    return authorUsername;
  }

  public void setAuthorUsername(String authorUsername) {
    this.authorUsername = authorUsername;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public Set<String> getTags() {
    return tags;
  }

  public void setTags(Set<String> tags) {
    this.tags = tags;
  }

  public long getViews() {
    return views;
  }

  public void setViews(long views) {
    this.views = views;
  }

  public long getLikeCount() {
    return likeCount;
  }

  public void setLikeCount(long likeCount) {
    this.likeCount = likeCount;
  }

  public long getCommentCount() {
    return commentCount;
  }

  public void setCommentCount(long commentCount) {
    this.commentCount = commentCount;
  }

  public int getReadingTimeMinutes() {
    return readingTimeMinutes;
  }

  public void setReadingTimeMinutes(int readingTimeMinutes) {
    this.readingTimeMinutes = readingTimeMinutes;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}

