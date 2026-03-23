package com.smartblog.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smartblog.exception.ApiException;
import com.smartblog.model.Blog;
import com.smartblog.model.Like;
import com.smartblog.model.User;
import com.smartblog.repository.BlogRepository;
import com.smartblog.repository.LikeRepository;
import com.smartblog.repository.UserRepository;

@Service
public class LikeService {
  private final LikeRepository likes;
  private final BlogRepository blogs;
  private final UserRepository users;

  public LikeService(LikeRepository likes, BlogRepository blogs, UserRepository users) {
    this.likes = likes;
    this.blogs = blogs;
    this.users = users;
  }

  @Transactional
  public long toggle(Long blogId, String username) {
    Blog blog = blogs.findById(blogId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Blog not found"));
    User user = users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

    var existing = likes.findByBlog_IdAndUser_Id(blogId, user.getId());
    if (existing.isPresent()) {
      likes.delete(existing.get());
      blog.setLikeCount(Math.max(0, blog.getLikeCount() - 1));
    } else {
      Like l = new Like();
      l.setBlog(blog);
      l.setUser(user);
      likes.save(l);
      blog.setLikeCount(blog.getLikeCount() + 1);
    }
    return blog.getLikeCount();
  }
}

