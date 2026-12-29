package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.LearningReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LearningReportRepo extends JpaRepository<LearningReport, Long> {
    Optional<LearningReport> findByCode(String code);
    List<LearningReport> findByUserKeyOrderByIssuedAtDesc(String userKey);
}