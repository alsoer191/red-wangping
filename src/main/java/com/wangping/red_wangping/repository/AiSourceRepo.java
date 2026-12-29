package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.AiSource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AiSourceRepo extends JpaRepository<AiSource, Long> {
    List<AiSource> findByCategory(String category);
}