package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.entity.Route;
import com.wangping.red_wangping.entity.Story;
import com.wangping.red_wangping.repository.RouteRepo;
import com.wangping.red_wangping.repository.StoryRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class StoryController {

    private static final int PAGE_SIZE = 10;

    private final StoryRepo storyRepo;
    private final RouteRepo routeRepo;

    public StoryController(StoryRepo storyRepo, RouteRepo routeRepo) {
        this.storyRepo = storyRepo;
        this.routeRepo = routeRepo;
    }

    @GetMapping("/stories")
    public Map<String, Object> list(@RequestParam(required = false) String type,
                                    @RequestParam(required = false) String q,
                                    @RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size,
                                    @RequestParam(required = false, defaultValue = "latest") String sort) {
        List<Story> all = storyRepo.findAll().stream()
                .filter(s -> "published".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.toList());

        if (type != null && !type.isBlank() && !"all".equalsIgnoreCase(type)) {
            all = all.stream().filter(s -> type.equalsIgnoreCase(s.getType())).collect(Collectors.toList());
        }

        if (q != null && !q.isBlank()) {
            String query = q.trim().toLowerCase();
            all = all.stream().filter(s ->
                    contains(s.getTitle(), query) || contains(s.getSummary(), query) || contains(s.getContent(), query))
                    .collect(Collectors.toList());
        }

        if ("viewed".equalsIgnoreCase(sort)) {
            all.sort(Comparator.comparing(Story::getViewCount, Comparator.nullsLast(Comparator.reverseOrder())));
        } else {
            all.sort(Comparator.comparing(Story::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        }

        int pageSize = (size != null && size > 0) ? size : PAGE_SIZE;
        int pageIndex = (page != null && page > 0) ? page - 1 : 0;
        int total = all.size();
        int from = Math.min(pageIndex * pageSize, total);
        int to = Math.min(from + pageSize, total);
        List<Story> data = to < from ? new ArrayList<>() : new ArrayList<>(all.subList(from, to));

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("total", total);
        return result;
    }

    @GetMapping("/stories/{id}")
    public Story detail(@PathVariable Long id) {
        Optional<Story> opt = storyRepo.findById(id);
        if (opt.isEmpty()) {
            return null;
        }
        Story story = opt.get();
        story.setViewCount(story.getViewCount() == null ? 1L : story.getViewCount() + 1);
        return storyRepo.save(story);
    }

    @GetMapping("/stories/{id}/related")
    public Map<String, Object> related(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        List<Story> otherStories = storyRepo.findAll().stream()
                .filter(s -> s.getStatus() != null && "published".equalsIgnoreCase(s.getStatus()))
                .filter(s -> !s.getId().equals(id))
                .sorted(Comparator.comparing(Story::getViewCount, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .collect(Collectors.toList());
        result.put("stories", otherStories);

        Optional<Story> opt = storyRepo.findById(id);
        List<Route> routes = new ArrayList<>();
        if (opt.isPresent()) {
            List<String> routeIds = JsonUtil.listOf(opt.get().getRelatedRouteIds());
            for (String ridStr : routeIds) {
                try {
                    Long rid = Long.valueOf(ridStr.trim());
                    routeRepo.findById(rid).ifPresent(routes::add);
                } catch (NumberFormatException ignored) {
                    // skip invalid route id
                }
            }
        }
        result.put("routes", routes);
        return result;
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}