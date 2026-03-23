package com.smartblog.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartblog.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
  Optional<Tag> findByNameIgnoreCase(String name);
  List<Tag> findByNameInIgnoreCase(Collection<String> names);
  boolean existsByNameIgnoreCase(String name);
}

