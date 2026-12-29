package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StoryRepo extends JpaRepository<Story, Long> {
    List<Story> findByTypeAndStatus(String type, String status);
    long countByStatus(String status);
}