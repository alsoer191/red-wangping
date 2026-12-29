package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RouteRepo extends JpaRepository<Route, Long> {
    Optional<Route> findByCode(String code);
    List<Route> findAllByStatus(String status);
}