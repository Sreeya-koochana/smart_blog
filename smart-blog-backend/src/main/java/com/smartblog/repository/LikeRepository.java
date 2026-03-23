package com.smartblog.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartblog.model.Like;

public interface LikeRepository extends JpaRepository<Like, Long> {
  Optional<Like> findByBlog_IdAndUser_Id(Long blogId, Long userId);
  long countByBlog_Id(Long blogId);
}

