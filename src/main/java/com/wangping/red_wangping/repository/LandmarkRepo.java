package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Landmark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LandmarkRepo extends JpaRepository<Landmark, Long> {
    List<Landmark> findAllByOrderBySortOrderAsc();
}