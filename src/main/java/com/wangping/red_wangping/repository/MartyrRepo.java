package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Martyr;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MartyrRepo extends JpaRepository<Martyr, Long> {
    List<Martyr> findByIsUnknown(Boolean isUnknown);
    long countByIsUnknown(Boolean isUnknown);
}