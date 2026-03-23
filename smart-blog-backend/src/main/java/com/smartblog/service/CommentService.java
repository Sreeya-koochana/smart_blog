package com.smartblog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartblog.dto.comment.CommentCreateRequest;
import com.smartblog.dto.comment.CommentResponse;
import com.smartblog.exception.ApiException;
import com.smartblog.model.Blog;
import com.smartblog.model.Comment;
import com.smartblog.model.User;
import com.smartblog.repository.BlogRepository;
import com.smartblog.repository.CommentRepository;
import com.smartblog.repository.UserRepository;

@Service
public class CommentService {
  private final CommentRepository comments;
  private final BlogRepository blogs;
  private final UserRepository users;

  public CommentService(CommentRepository comments, BlogRepository blogs, UserRepository users) {
    this.comments = comments;
    this.blogs = blogs;
    this.users = users;
  }

  @Transactional
  public CommentResponse add(Long blogId, CommentCreateRequest req, String username) {
    Blog blog = blogs.findById(blogId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blog not found"));
    User user = users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

    Comment c = new Comment();
    c.setBlog(blog);
    c.setUser(user);
    c.setContent(req.getContent());
    Comment saved = comments.save(c);

    blog.setCommentCount(blog.getCommentCount() + 1);
    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public Page<CommentResponse> list(Long blogId, Pageable pageable) {
    return comments.findByBlog_Id(blogId, pageable).map(this::toResponse);
  }

  private CommentResponse toResponse(Comment c) {
    return new CommentResponse(
        c.getId(), c.getBlog().getId(), c.getUser().getUsername(), c.getContent(), c.getCreatedAt());
  }
}

