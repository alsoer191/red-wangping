package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RouteStopRepo extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByRouteIdOrderBySortOrderAsc(Long routeId);
}