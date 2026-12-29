package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Martyr;
import com.wangping.red_wangping.repository.MartyrRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class MartyrController {

    private static final int PAGE_SIZE = 20;

    private final MartyrRepo martyrRepo;

    public MartyrController(MartyrRepo martyrRepo) {
        this.martyrRepo = martyrRepo;
    }

    @GetMapping("/martyrs")
    public Map<String, Object> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String nativePlace,
                                    @RequestParam(required = false) Integer year,
                                    @RequestParam(required = false) Boolean isUnknown,
                                    @RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size) {
        List<Martyr> all = martyrRepo.findAll().stream()
                .filter(m -> "published".equalsIgnoreCase(m.getStatus()))
                .collect(Collectors.toList());

        if (q != null && !q.isBlank()) {
            String query = q.trim().toLowerCase();
            all = all.stream().filter(m ->
                    contains(m.getName(), query) || contains(m.getNativePlace(), query) || contains(m.getUnit(), query))
                    .collect(Collectors.toList());
        }

        if (nativePlace != null && !nativePlace.isBlank()) {
            all = all.stream().filter(m -> contains(m.getNativePlace(), nativePlace.trim())).collect(Collectors.toList());
        }

        if (year != null) {
            all = all.stream().filter(m ->
                    (m.getBirthYear() != null && m.getBirthYear().equals(year))
                            || (m.getDeathYear() != null && m.getDeathYear().equals(year)))
                    .collect(Collectors.toList());
        }

        if (isUnknown != null) {
            all = all.stream().filter(m -> isUnknown.equals(Boolean.TRUE.equals(m.getIsUnknown())))
                    .collect(Collectors.toList());
        }

        int pageSize = (size != null && size > 0) ? size : PAGE_SIZE;
        int pageIndex = (page != null && page > 0) ? page - 1 : 0;
        int total = all.size();
        int from = Math.min(pageIndex * pageSize, total);
        int to = Math.min(from + pageSize, total);

        Map<String, Object> result = new HashMap<>();
        result.put("data", to < from ? new ArrayList<Martyr>() : new ArrayList<>(all.subList(from, to)));
        result.put("total", total);
        return result;
    }

    @GetMapping("/martyrs/{id}")
    public Martyr detail(@PathVariable Long id) {
        return martyrRepo.findById(id).orElse(null);
    }

    @GetMapping("/martyrs/initials")
    public Map<String, Object> initials() {
        List<Martyr> named = martyrRepo.findAll().stream()
                .filter(m -> m.getStatus() != null && "published".equalsIgnoreCase(m.getStatus()))
                .filter(m -> !Boolean.TRUE.equals(m.getIsUnknown()))
                .collect(Collectors.toList());

        Map<Character, Integer> counts = new HashMap<>();
        for (Martyr m : named) {
            if (m.getName() == null || m.getName().isEmpty()) {
                continue;
            }
            char initial = m.getName().charAt(0);
            counts.put(initial, counts.getOrDefault(initial, 0) + 1);
        }

        List<Map<String, Object>> initialsList = new ArrayList<>();
        counts.entrySet().stream()
                .sorted(Map.Entry.<Character, Integer>comparingByValue(Comparator.reverseOrder()))
                .forEach(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("initial", String.valueOf(e.getKey()));
                    row.put("count", e.getValue());
                    initialsList.add(row);
                });

        Map<String, Object> result = new HashMap<>();
        result.put("initials", initialsList);
        return result;
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}