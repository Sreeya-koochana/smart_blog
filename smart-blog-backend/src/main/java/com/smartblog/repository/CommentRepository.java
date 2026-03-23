package com.smartblog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartblog.model.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
  Page<Comment> findByBlog_Id(Long blogId, Pageable pageable);
}

