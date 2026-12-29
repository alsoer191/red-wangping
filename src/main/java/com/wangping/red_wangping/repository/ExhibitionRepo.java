package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Exhibition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExhibitionRepo extends JpaRepository<Exhibition, Long> {
    List<Exhibition> findAllByStatus(String status);
}