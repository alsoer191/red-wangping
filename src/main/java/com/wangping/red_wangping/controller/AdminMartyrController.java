package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Martyr;
import com.wangping.red_wangping.repository.MartyrRepo;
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
public class AdminMartyrController {

    private final MartyrRepo martyrRepo;

    public AdminMartyrController(MartyrRepo martyrRepo) {
        this.martyrRepo = martyrRepo;
    }

    @GetMapping("/martyrs")
    public Map<String, Object> list(@RequestParam(required = false) String q) {
        List<Martyr> all = martyrRepo.findAll();
        if (q != null && !q.isBlank()) {
            String query = q.trim().toLowerCase();
            all = all.stream().filter(m ->
                    contains(m.getName(), query) || contains(m.getNativePlace(), query) || contains(m.getUnit(), query))
                    .collect(Collectors.toList());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("data", all);
        result.put("total", all.size());
        return result;
    }

    @PostMapping("/martyrs")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        if (isBlank(body.get("sources"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "source 必填"));
        }
        String nameErr = validateName(asString(body.get("name")));
        if (nameErr != null) {
            return ResponseEntity.badRequest().body(Map.of("message", nameErr));
        }
        Martyr martyr = new Martyr();
        apply(martyr, body);
        return ResponseEntity.ok(martyrRepo.save(martyr));
    }

    @PutMapping("/martyrs/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Martyr> opt = martyrRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "未找到"));
        }
        if (isBlank(body.get("sources"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "source 必填"));
        }
        if (body.containsKey("name")) {
            String nameErr = validateName(asString(body.get("name")));
            if (nameErr != null) {
                return ResponseEntity.badRequest().body(Map.of("message", nameErr));
            }
        }
        Martyr martyr = opt.get();
        apply(martyr, body);
        return ResponseEntity.ok(martyrRepo.save(martyr));
    }

    /**
     * 姓名约束：必须是 2 到 5 个汉字（不含空格、字母、数字、标点）。
     * 返回 null 表示通过，否则返回错误提示。
     * 无名烈士允许留空，由“无名烈士”占位统一处理。
     */
    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            return "姓名必填";
        }
        String trimmed = name.trim();
        if (trimmed.contains("无名")) {
            return null;
        }
        if (!trimmed.matches("^[\\u4e00-\\u9fa5]{2,5}$")) {
            return "姓名必须是 2 到 5 个汉字（不能包含字母、数字、空格或标点）";
        }
        return null;
    }

    @DeleteMapping("/martyrs/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        martyrRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping("/martyrs/import")
    public Map<String, Object> importRows(@RequestBody Map<String, Object> body) {
        Object rowsObj = body.get("rows");
        List<Map<String, Object>> rows = new ArrayList<>();
        if (rowsObj instanceof List) {
            for (Object o : (List<?>) rowsObj) {
                if (o instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    rows.add(m);
                }
            }
        }
        int inserted = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            if (isBlank(row.get("sources"))) {
                continue;
            }
            String nameErr = validateName(asString(row.get("name")));
            if (nameErr != null) {
                skipped++;
                errors.add(String.valueOf(row.get("name")) + "：" + nameErr);
                continue;
            }
            Martyr martyr = new Martyr();
            apply(martyr, row);
            martyrRepo.save(martyr);
            inserted++;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("inserted", inserted);
        result.put("skipped", skipped);
        result.put("errors", errors);
        return result;
    }

    private void apply(Martyr m, Map<String, Object> body) {
        if (body.containsKey("name")) m.setName(asString(body.get("name")));
        if (body.containsKey("gender")) m.setGender(asString(body.get("gender")));
        if (body.containsKey("birthYear")) m.setBirthYear(asInt(body.get("birthYear")));
        if (body.containsKey("deathYear")) m.setDeathYear(asInt(body.get("deathYear")));
        if (body.containsKey("nativePlace")) m.setNativePlace(asString(body.get("nativePlace")));
        if (body.containsKey("unit")) m.setUnit(asString(body.get("unit")));
        if (body.containsKey("rankTitle")) m.setRankTitle(asString(body.get("rankTitle")));
        if (body.containsKey("cemeteryArea")) m.setCemeteryArea(asString(body.get("cemeteryArea")));
        if (body.containsKey("epitaph")) m.setEpitaph(asString(body.get("epitaph")));
        if (body.containsKey("bio")) m.setBio(asString(body.get("bio")));
        if (body.containsKey("photo")) m.setPhoto(asString(body.get("photo")));
        if (body.containsKey("isUnknown")) m.setIsUnknown(asBoolean(body.get("isUnknown")));
        if (body.containsKey("sources")) m.setSources(asString(body.get("sources")));
        if (body.containsKey("authorization")) m.setAuthorization(asString(body.get("authorization")));
        if (body.containsKey("status")) m.setStatus(asString(body.get("status")));
        m.setUpdatedAt(LocalDateTime.now());
    }

    private static boolean isBlank(Object o) { return o == null || String.valueOf(o).isBlank(); }
    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }
    private static Integer asInt(Object o) {
        if (o == null) return null;
        try { return Integer.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
    private static Boolean asBoolean(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o);
        return "true".equalsIgnoreCase(s) || "1".equals(s);
    }
    private static boolean contains(String v, String query) { return v != null && v.toLowerCase().contains(query); }
}