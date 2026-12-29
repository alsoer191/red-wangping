package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.entity.Route;
import com.wangping.red_wangping.entity.RouteStop;
import com.wangping.red_wangping.repository.RouteRepo;
import com.wangping.red_wangping.repository.RouteStopRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminRouteController {

    private final RouteRepo routeRepo;
    private final RouteStopRepo routeStopRepo;
    private final RouteController routeController;

    public AdminRouteController(RouteRepo routeRepo, RouteStopRepo routeStopRepo, RouteController routeController) {
        this.routeRepo = routeRepo;
        this.routeStopRepo = routeStopRepo;
        this.routeController = routeController;
    }

    @GetMapping("/routes")
    public List<Map<String, Object>> list() {
        return routeRepo.findAll().stream().map(routeController::toRouteMap).collect(Collectors.toList());
    }

    @PostMapping("/routes")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        Route route = new Route();
        apply(route, body);
        return ResponseEntity.ok(routeRepo.save(route));
    }

    @PutMapping("/routes/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Route> opt = routeRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "未找到"));
        }
        Route route = opt.get();
        apply(route, body);
        return ResponseEntity.ok(routeRepo.save(route));
    }

    @DeleteMapping("/routes/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        routeRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PutMapping("/routes/{id}/stops")
    public ResponseEntity<?> upsertStops(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Route> routeOpt = routeRepo.findById(id);
        if (routeOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "路线未找到"));
        }
        Route route = routeOpt.get();

        Object stopsObj = body.get("stops");
        List<Map<String, Object>> stops = new ArrayList<>();
        if (stopsObj instanceof List) {
            for (Object o : (List<?>) stopsObj) {
                if (o instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    stops.add(m);
                }
            }
        }

        // Delete existing stops for this route, then re-insert sequentially.
        for (RouteStop old : routeStopRepo.findByRouteIdOrderBySortOrderAsc(id)) {
            routeStopRepo.delete(old);
        }

        int order = 0;
        for (Map<String, Object> stopRow : stops) {
            RouteStop ns = new RouteStop();
            ns.setRouteId(id);
            ns.setSortOrder(order);
            ns.setName(asString(stopRow.get("name")));
            ns.setStayMin(asInt(stopRow.get("stayMin"), 20));
            ns.setSpiritKeyword(asString(stopRow.get("spiritKeyword")));
            ns.setLearningGoal(asString(stopRow.get("learningGoal")));
            ns.setQuestion(asString(stopRow.get("question")));
            ns.setSourceContent(asString(stopRow.get("sourceContent")));
            if (stopRow.get("sources") != null) {
                Object src = stopRow.get("sources");
                if (src instanceof String) {
                    ns.setSources((String) src);
                } else {
                    ns.setSources(JsonUtil.toJson(src));
                }
            }
            if (stopRow.get("storyIds") != null) {
                Object sid = stopRow.get("storyIds");
                if (sid instanceof String) {
                    ns.setStoryIds((String) sid);
                } else {
                    ns.setStoryIds(JsonUtil.toJson(sid));
                }
            }
            ns.setLandmarkId(asLong(stopRow.get("landmarkId")));
            routeStopRepo.save(ns);
            order++;
        }

        route.setStopCount(order);
        routeRepo.save(route);

        return ResponseEntity.ok(routeController.toRouteMap(route));
    }

    private void apply(Route r, Map<String, Object> body) {
        if (body.containsKey("code")) r.setCode(asString(body.get("code")));
        if (body.containsKey("title")) r.setTitle(asString(body.get("title")));
        if (body.containsKey("theme")) r.setTheme(asString(body.get("theme")));
        if (body.containsKey("spiritKeywords")) r.setSpiritKeywords(asString(body.get("spiritKeywords")));
        if (body.containsKey("audiences")) r.setAudiences(asString(body.get("audiences")));
        if (body.containsKey("durationMin")) r.setDurationMin(asInt(body.get("durationMin"), 0));
        if (body.containsKey("walkDistanceKm")) r.setWalkDistanceKm(new java.math.BigDecimal(String.valueOf(body.get("walkDistanceKm"))));
        if (body.containsKey("isAccessible")) r.setIsAccessible(asBoolean(body.get("isAccessible")));
        if (body.containsKey("summary")) r.setSummary(asString(body.get("summary")));
        if (body.containsKey("description")) r.setDescription(asString(body.get("description")));
        if (body.containsKey("cover")) r.setCover(asString(body.get("cover")));
        if (body.containsKey("stopCount")) r.setStopCount(asInt(body.get("stopCount"), 0));
        if (body.containsKey("status")) r.setStatus(asString(body.get("status")));
    }

    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }
    private static Integer asInt(Object o, Integer def) {
        if (o == null) return def;
        try { return Integer.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return def; }
    }
    private static Long asLong(Object o) {
        if (o == null) return null;
        try { return Long.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
    private static Boolean asBoolean(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o);
        return "true".equalsIgnoreCase(s) || "1".equals(s);
    }
}