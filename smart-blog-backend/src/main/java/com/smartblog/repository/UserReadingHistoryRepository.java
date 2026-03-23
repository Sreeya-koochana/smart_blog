package com.smartblog.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartblog.model.UserReadingHistory;

public interface UserReadingHistoryRepository extends JpaRepository<UserReadingHistory, Long> {
  Optional<UserReadingHistory> findByUserIdAndBlogId(Long userId, Long blogId);
}

