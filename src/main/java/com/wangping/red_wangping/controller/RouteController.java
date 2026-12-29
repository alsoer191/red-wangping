package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.dto.RoutePlanRequest;
import com.wangping.red_wangping.entity.Route;
import com.wangping.red_wangping.entity.RouteStop;
import com.wangping.red_wangping.repository.RouteRepo;
import com.wangping.red_wangping.repository.RouteStopRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class RouteController {

    private final RouteRepo routeRepo;
    private final RouteStopRepo routeStopRepo;

    public RouteController(RouteRepo routeRepo, RouteStopRepo routeStopRepo) {
        this.routeRepo = routeRepo;
        this.routeStopRepo = routeStopRepo;
    }

    @GetMapping("/routes")
    public List<Map<String, Object>> list() {
        return routeRepo.findAllByStatus("published").stream()
                .map(this::toRouteMap)
                .collect(Collectors.toList());
    }

    @GetMapping("/routes/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        Optional<Route> opt = routeRepo.findById(id);
        return opt.map(this::toRouteMap).orElse(null);
    }

    @PostMapping("/routes/plan")
    public Map<String, Object> plan(@RequestBody RoutePlanRequest req) {
        String theme = req.getTheme();
        String codeByTheme = THEME_ROUTE.get(theme);
        if (codeByTheme == null) {
            codeByTheme = "R05";
        }

        Route recommended = null;
        Route alternative = null;

        // Prefer matching published route by code, else fall back to any published.
        List<Route> published = routeRepo.findAllByStatus("published");
        for (Route r : published) {
            if (codeByTheme.equals(r.getCode())) {
                recommended = r;
                break;
            }
        }
        if (recommended == null && !published.isEmpty()) {
            recommended = published.get(0);
        }
        if (recommended == null) {
            recommended = routeRepo.findAll().isEmpty() ? null : routeRepo.findAll().get(0);
        }

        if (recommended != null) {
            for (Route r : published) {
                if (!r.getId().equals(recommended.getId())) {
                    alternative = r;
                    break;
                }
            }
            if (alternative == null) {
                for (Route r : routeRepo.findAll()) {
                    if (!r.getId().equals(recommended.getId())) {
                        alternative = r;
                        break;
                    }
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        if (recommended == null) {
            result.put("recommended", null);
            result.put("alternative", null);
            result.put("message", "暂无可推荐路线");
            return result;
        }

        List<RouteStop> stops = routeStopRepo.findByRouteIdOrderBySortOrderAsc(recommended.getId());
        String duration = req.getDuration();
        List<RouteStop> trimmed = new ArrayList<>(stops);
        String message;
        if ("2h".equalsIgnoreCase(duration)) {
            trimmed = stops.size() > 3 ? new ArrayList<>(stops.subList(0, 3)) : new ArrayList<>(stops);
            message = "已根据时长【2小时】精简为 " + trimmed.size() + " 站";
        } else if ("half_day".equalsIgnoreCase(duration) || "1day".equalsIgnoreCase(duration)) {
            message = "已根据时长【" + duration + "】安排全部 " + trimmed.size() + " 站";
        } else {
            message = "推荐路线已生成";
        }

        List<Map<String, Object>> stopMaps = new ArrayList<>();
        for (RouteStop s : trimmed) {
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("name", s.getName());
            sm.put("stayMin", s.getStayMin());
            sm.put("spiritKeyword", s.getSpiritKeyword());
            sm.put("landmarkId", s.getLandmarkId());
            sm.put("learningGoal", s.getLearningGoal());
            sm.put("question", s.getQuestion());
            stopMaps.add(sm);
        }

        Map<String, Object> recMap = new LinkedHashMap<>();
        recMap.put("routeId", recommended.getId());
        recMap.put("title", recommended.getTitle());
        recMap.put("durationMin", recommended.getDurationMin());
        recMap.put("walkDistanceKm", recommended.getWalkDistanceKm());
        recMap.put("stops", stopMaps);
        recMap.put("spiritKeywords", JsonUtil.listOf(recommended.getSpiritKeywords()));
        recMap.put("summary", recommended.getSummary());
        recMap.put("accessible", Boolean.TRUE.equals(recommended.getIsAccessible()));

        Map<String, Object> altMap = null;
        if (alternative != null) {
            altMap = new LinkedHashMap<>();
            altMap.put("routeId", alternative.getId());
            altMap.put("title", alternative.getTitle());
        }

        result.put("recommended", recMap);
        result.put("alternative", altMap);
        result.put("message", message);
        return result;
    }

    @GetMapping("/routes/{id}/cards/{stopId}")
    public Map<String, Object> card(@PathVariable Long id,
                                    @PathVariable Long stopId,
                                    @RequestParam(required = false) String audience) {
        Optional<RouteStop> opt = routeStopRepo.findById(stopId);
        if (opt.isEmpty()) {
            return null;
        }
        RouteStop stop = opt.get();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", stop.getId());
        map.put("name", stop.getName());
        map.put("stayMin", stop.getStayMin());
        map.put("spiritKeyword", stop.getSpiritKeyword());
        map.put("learningGoal", stop.getLearningGoal());
        map.put("sourceContent", stop.getSourceContent());
        map.put("sources", JsonUtil.toList(stop.getSources()));
        map.put("question", stop.getQuestion());
        map.put("audioUrl", stop.getAudioUrl());

        String goal = stop.getLearningGoal();
        String questionFinal = stop.getQuestion();
        String audienceUsed = audience;
        if (audience != null && !audience.isBlank()) {
            // stop.versions is TEXT JSON on some entities; RouteStop itself is not
            // declared with a versions field in this build, so we only track the audience key.
            audienceUsed = audience;
        }
        map.put("audience", audienceUsed);
        map.put("goal", goal);
        map.put("questionFinal", questionFinal == null ? stop.getQuestion() : questionFinal);
        return map;
    }

    /** Shape a route with stops and parsed keyword/audience arrays. */
    public Map<String, Object> toRouteMap(Route r) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId());
        map.put("code", r.getCode());
        map.put("title", r.getTitle());
        map.put("theme", r.getTheme());
        map.put("spiritKeywords", JsonUtil.listOf(r.getSpiritKeywords()));
        map.put("audiences", JsonUtil.listOf(r.getAudiences()));
        map.put("durationMin", r.getDurationMin());
        map.put("walkDistanceKm", r.getWalkDistanceKm() == null ? BigDecimal.ZERO : r.getWalkDistanceKm());
        map.put("isAccessible", Boolean.TRUE.equals(r.getIsAccessible()));
        map.put("summary", r.getSummary());
        map.put("description", r.getDescription());
        map.put("cover", r.getCover());
        map.put("status", r.getStatus());

        List<RouteStop> stops = routeStopRepo.findByRouteIdOrderBySortOrderAsc(r.getId());
        map.put("stopCount", stops.size());
        List<Map<String, Object>> stopMaps = new ArrayList<>();
        for (RouteStop s : stops) {
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("id", s.getId());
            sm.put("routeId", s.getRouteId());
            sm.put("name", s.getName());
            sm.put("stayMin", s.getStayMin());
            sm.put("spiritKeyword", s.getSpiritKeyword());
            sm.put("learningGoal", s.getLearningGoal());
            sm.put("question", s.getQuestion());
            sm.put("sourceContent", s.getSourceContent());
            sm.put("sources", JsonUtil.toList(s.getSources()));
            sm.put("audioUrl", s.getAudioUrl());
            sm.put("sortOrder", s.getSortOrder());
            sm.put("landmarkId", s.getLandmarkId());
            sm.put("storyIds", JsonUtil.listOf(s.getStoryIds()));
            stopMaps.add(sm);
        }
        map.put("stops", stopMaps);
        return map;
    }

    private static final Map<String, String> THEME_ROUTE = Map.of(
            "martyr", "R01",
            "hospital", "R02",
            "slogan", "R03",
            "keeper", "R04",
            "comprehensive", "R05");
}