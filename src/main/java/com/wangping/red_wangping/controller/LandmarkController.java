package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.entity.Landmark;
import com.wangping.red_wangping.repository.LandmarkRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LandmarkController {

    private final LandmarkRepo landmarkRepo;

    public LandmarkController(LandmarkRepo landmarkRepo) {
        this.landmarkRepo = landmarkRepo;
    }

    @GetMapping("/landmarks")
    public List<Map<String, Object>> list() {
        List<Landmark> landmarks = landmarkRepo.findAllByOrderBySortOrderAsc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Landmark l : landmarks) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", l.getId());
            map.put("name", l.getName());
            map.put("positionJson", l.getPositionJson());
            map.put("description", l.getDescription());
            map.put("category", l.getCategory());
            map.put("sortOrder", l.getSortOrder());
            map.put("storyIds", JsonUtil.listOf(l.getStoryIds()));
            map.put("routeIds", JsonUtil.listOf(l.getRouteIds()));
            result.add(map);
        }
        return result;
    }
}