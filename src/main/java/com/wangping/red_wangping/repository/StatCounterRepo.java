package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.StatCounter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StatCounterRepo extends JpaRepository<StatCounter, String> {
    Optional<StatCounter> findByCounterKey(String counterKey);
}