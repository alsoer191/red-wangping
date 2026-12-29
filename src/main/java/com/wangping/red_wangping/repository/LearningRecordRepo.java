package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.LearningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LearningRecordRepo extends JpaRepository<LearningRecord, Long> {
    List<LearningRecord> findByUserKeyOrderByCreatedAtDesc(String userKey);
    long countByUserKey(String userKey);
    List<LearningRecord> findAllByOrderByCreatedAtDesc();
}