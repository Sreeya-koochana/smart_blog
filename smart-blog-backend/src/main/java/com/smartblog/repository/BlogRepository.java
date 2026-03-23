package com.smartblog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smartblog.model.Blog;

public interface BlogRepository extends JpaRepository<Blog, Long> {

  @Query(
      """
      select distinct b from Blog b
      left join b.tags t
      left join b.category c
      where (:q is null or lower(b.title) like lower(concat('%', :q, '%')))
        and (:category is null or lower(c.name) = lower(:category))
        and (:tag is null or lower(t.name) = lower(:tag))
      """)
  Page<Blog> search(
      @Param("q") String q,
      @Param("category") String category,
      @Param("tag") String tag,
      Pageable pageable);
}

