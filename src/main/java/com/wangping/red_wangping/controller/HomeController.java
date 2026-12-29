package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.dto.HomeStatsDto;
import com.wangping.red_wangping.entity.StatCounter;
import com.wangping.red_wangping.repository.MartyrRepo;
import com.wangping.red_wangping.repository.StatCounterRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class HomeController {

    private final StatCounterRepo statCounterRepo;
    private final MartyrRepo martyrRepo;

    public HomeController(StatCounterRepo statCounterRepo, MartyrRepo martyrRepo) {
        this.statCounterRepo = statCounterRepo;
        this.martyrRepo = martyrRepo;
    }

    @GetMapping("/home/stats")
    public HomeStatsDto stats() {
        HomeStatsDto dto = new HomeStatsDto();
        // Fallback constants from seed data.
        dto.setMartyrTotal(counter("MARTYR_TOTAL", 25048L));
        dto.setUnknownTotal(counter("UNKNOWN_TOTAL", 17225L));
        dto.setNamedTotal(counter("NAMED_TOTAL", 7823L));
        dto.setSteps(counter("STEPS", 341L));
        dto.setFlowers(counter("FLOWERS", 1024L));
        dto.setStarsLit(counter("STARS_LIT", 3217L));
        return dto;
    }

    private Long counter(String key, long fallback) {
        Optional<StatCounter> c = statCounterRepo.findByCounterKey(key);
        return c.map(StatCounter::getValue).orElse(fallback);
    }
}