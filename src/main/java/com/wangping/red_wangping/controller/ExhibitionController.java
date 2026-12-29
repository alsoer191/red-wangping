package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.entity.Exhibition;
import com.wangping.red_wangping.repository.ExhibitionRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ExhibitionController {

    private final ExhibitionRepo exhibitionRepo;

    public ExhibitionController(ExhibitionRepo exhibitionRepo) {
        this.exhibitionRepo = exhibitionRepo;
    }

    @GetMapping("/exhibitions")
    public List<Exhibition> list() {
        return exhibitionRepo.findAllByStatus("published");
    }

    @GetMapping("/exhibitions/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        Optional<Exhibition> opt = exhibitionRepo.findById(id);
        if (opt.isEmpty()) {
            return null;
        }
        Exhibition e = opt.get();
        e.setViewCount(e.getViewCount() == null ? 1L : e.getViewCount() + 1);
        exhibitionRepo.save(e);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getId());
        map.put("title", e.getTitle());
        map.put("subtitle", e.getSubtitle());
        map.put("theme", e.getTheme());
        map.put("cover", e.getCover());
        map.put("sections", JsonUtil.toList(e.getSections()));
        map.put("relatedStoryIds", JsonUtil.listOf(e.getRelatedStoryIds()));
        map.put("status", e.getStatus());
        map.put("viewCount", e.getViewCount());
        return map;
    }
}