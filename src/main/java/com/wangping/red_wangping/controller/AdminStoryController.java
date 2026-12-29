package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Story;
import com.wangping.red_wangping.repository.StoryRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminStoryController {

    private static final int PAGE_SIZE = 10;

    private final StoryRepo storyRepo;

    public AdminStoryController(StoryRepo storyRepo) {
        this.storyRepo = storyRepo;
    }

    @GetMapping("/stories")
    public Map<String, Object> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size) {
        List<Story> all = storyRepo.findAll();
        if (status != null && !status.isBlank()) {
            all = all.stream().filter(s -> status.equalsIgnoreCase(s.getStatus())).collect(Collectors.toList());
        }
        if (q != null && !q.isBlank()) {
            String query = q.trim().toLowerCase();
            all = all.stream().filter(s ->
                    contains(s.getTitle(), query) || contains(s.getType(), query) || contains(s.getContent(), query))
                    .collect(Collectors.toList());
        }

        int pageSize = (size != null && size > 0) ? size : PAGE_SIZE;
        int pageIndex = (page != null && page > 0) ? page - 1 : 0;
        int total = all.size();
        int from = Math.min(pageIndex * pageSize, total);
        int to = Math.min(from + pageSize, total);

        Map<String, Object> result = new HashMap<>();
        result.put("data", to < from ? new ArrayList<Story>() : new ArrayList<>(all.subList(from, to)));
        result.put("total", total);
        return result;
    }

    @PostMapping("/stories")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        if (isBlank(body.get("sources"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "source 必填"));
        }
        String authorization = asString(body.get("authorization"));
        String status = asString(body.get("status"));
        if (!"authorized".equalsIgnoreCase(authorization) && "published".equalsIgnoreCase(status)) {
            return ResponseEntity.badRequest().body(Map.of("message", "未授权内容不可发布"));
        }
        Story story = new Story();
        apply(story, body);
        return ResponseEntity.ok(storyRepo.save(story));
    }

    @PutMapping("/stories/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Story> opt = storyRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "未找到"));
        }
        if (isBlank(body.get("sources"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "source 必填"));
        }
        String authorization = asString(body.get("authorization"));
        String status = asString(body.get("status"));
        if (!"authorized".equalsIgnoreCase(authorization) && "published".equalsIgnoreCase(status)) {
            return ResponseEntity.badRequest().body(Map.of("message", "未授权内容不可发布"));
        }
        Story story = opt.get();
        apply(story, body);
        return ResponseEntity.ok(storyRepo.save(story));
    }

    @DeleteMapping("/stories/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        storyRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private void apply(Story s, Map<String, Object> body) {
        if (body.containsKey("type")) s.setType(asString(body.get("type")));
        if (body.containsKey("title")) s.setTitle(asString(body.get("title")));
        if (body.containsKey("summary")) s.setSummary(asString(body.get("summary")));
        if (body.containsKey("content")) s.setContent(asString(body.get("content")));
        if (body.containsKey("coverImage")) s.setCoverImage(asString(body.get("coverImage")));
        if (body.containsKey("audioUrl")) s.setAudioUrl(asString(body.get("audioUrl")));
        if (body.containsKey("audioTranscript")) s.setAudioTranscript(asString(body.get("audioTranscript")));
        if (body.containsKey("readMinutes")) s.setReadMinutes(asInt(body.get("readMinutes")));
        if (body.containsKey("images")) s.setImages(asString(body.get("images")));
        if (body.containsKey("sources")) s.setSources(asString(body.get("sources")));
        if (body.containsKey("relatedRouteIds")) s.setRelatedRouteIds(asString(body.get("relatedRouteIds")));
        if (body.containsKey("relatedMartyrIds")) s.setRelatedMartyrIds(asString(body.get("relatedMartyrIds")));
        if (body.containsKey("authorization")) s.setAuthorization(asString(body.get("authorization")));
        if (body.containsKey("status")) s.setStatus(asString(body.get("status")));
        s.setUpdatedAt(LocalDateTime.now());
    }

    private static boolean isBlank(Object o) {
        return o == null || String.valueOf(o).isBlank();
    }
    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }
    private static Integer asInt(Object o) {
        if (o == null) return null;
        try { return Integer.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
    private static boolean contains(String v, String query) { return v != null && v.toLowerCase().contains(query); }
}