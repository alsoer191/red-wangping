package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.JsonUtil;
import com.wangping.red_wangping.common.MD5Util;
import com.wangping.red_wangping.dto.LearningReportDto;
import com.wangping.red_wangping.entity.LearningRecord;
import com.wangping.red_wangping.entity.LearningReport;
import com.wangping.red_wangping.repository.LearningRecordRepo;
import com.wangping.red_wangping.repository.LearningReportRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/api")
public class LearningController {

    private final LearningRecordRepo recordRepo;
    private final LearningReportRepo reportRepo;
    private final com.wangping.red_wangping.repository.UserRepo userRepo;

    public LearningController(LearningRecordRepo recordRepo,
                              LearningReportRepo reportRepo,
                              com.wangping.red_wangping.repository.UserRepo userRepo) {
        this.recordRepo = recordRepo;
        this.reportRepo = reportRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/learning/records")
    public Map<String, Object> records(@RequestParam(required = false) String userKey) {
        String key = (userKey == null || userKey.isBlank()) ? "guest" : userKey;
        Map<String, Object> result = new HashMap<>();
        List<LearningRecord> records = recordRepo.findByUserKeyOrderByCreatedAtDesc(key);
        result.put("records", records == null ? new ArrayList<>() : records);

        List<LearningReport> reports = reportRepo.findByUserKeyOrderByIssuedAtDesc(key);
        List<LearningReportDto> dtos = new ArrayList<>();
        if (reports != null) {
            for (LearningReport r : reports) {
                dtos.add(toDto(r));
            }
        }
        result.put("reports", dtos);
        return result;
    }

    @PostMapping("/learning/records")
    public ResponseEntity<?> saveRecord(@RequestBody Map<String, Object> body) {
        String userKey = body.get("userKey") == null ? "guest" : String.valueOf(body.get("userKey"));

        // 学习卡记录必须登录
        if (!userRepo.existsByPhone(userKey)) {
            Map<String, Object> err = new HashMap<>();
            err.put("needLogin", true);
            err.put("message", "请先登录后再记录学习内容");
            return ResponseEntity.status(401).body(err);
        }

        LearningRecord rec = new LearningRecord();
        rec.setUserKey(userKey);
        rec.setRouteId(asLong(body.get("routeId")));
        rec.setStopId(asLong(body.get("stopId")));
        rec.setRouteCode(asString(body.get("routeCode")));
        rec.setStopName(asString(body.get("stopName")));
        rec.setRecordType(asString(body.get("recordType")));
        rec.setContent(asString(body.get("content")));
        rec.setPhotoUrl(asString(body.get("photoUrl")));
        rec.setSynced(true);
        return ResponseEntity.ok(recordRepo.save(rec));
    }

    /** 后台：查看全部学习记录（含提交人手机号） */
    @GetMapping("/admin/learning/records")
    public List<Map<String, Object>> adminRecords() {
        List<LearningRecord> all = recordRepo.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> out = new ArrayList<>();
        for (LearningRecord r : all) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("userKey", r.getUserKey());
            m.put("routeId", r.getRouteId());
            m.put("stopName", r.getStopName());
            m.put("recordType", r.getRecordType());
            m.put("content", r.getContent());
            m.put("createdAt", r.getCreatedAt() == null ? null : r.getCreatedAt().toString());
            out.add(m);
        }
        return out;
    }

    @PostMapping("/learning/reports")
    public LearningReportDto createReport(@RequestBody Map<String, Object> body) {
        String userKey = body.get("userKey") == null ? "guest" : String.valueOf(body.get("userKey"));
        String routeCode = asString(body.get("routeCode"));
        String routeTitle = asString(body.get("routeTitle"));
        int stopsVisited = body.get("stopsVisited") == null ? 0 : Integer.parseInt(String.valueOf(body.get("stopsVisited")));
        int stopsTotal = body.get("stopsTotal") == null ? 0 : Integer.parseInt(String.valueOf(body.get("stopsTotal")));

        long count = reportRepo.count();
        String code = "WP-" + LocalDateTime.now().getYear() + "-" + String.format("%04d", count + 1);
        String verifyHash = MD5Util.md5(code + userKey);

        LearningReport report = new LearningReport();
        report.setCode(code);
        report.setUserKey(userKey);
        report.setRouteCode(routeCode);
        report.setRouteTitle(routeTitle);
        report.setStopsVisited(stopsVisited);
        report.setStopsTotal(stopsTotal);
        report.setDisplayName(asString(body.get("displayName")));
        report.setNote(asString(body.get("note")));
        report.setNamesList(asJsonField(body.get("namesList")));
        report.setSourceList(asJsonField(body.get("sourceList")));
        report.setVerifyHash(verifyHash);
        report.setIssuedAt(LocalDateTime.now());

        LearningReport saved = reportRepo.save(report);
        return toDto(saved);
    }

    @GetMapping("/learning/reports/{code}")
    public ResponseEntity<LearningReportDto> reportByCode(@PathVariable String code) {
        Optional<LearningReport> opt = reportRepo.findByCode(code);
        return opt.map(l -> ResponseEntity.ok(toDto(l))).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private LearningReportDto toDto(LearningReport r) {
        LearningReportDto dto = new LearningReportDto();
        dto.setId(r.getId());
        dto.setCode(r.getCode());
        dto.setUserKey(r.getUserKey());
        dto.setRouteCode(r.getRouteCode());
        dto.setRouteTitle(r.getRouteTitle());
        dto.setStopsVisited(r.getStopsVisited());
        dto.setStopsTotal(r.getStopsTotal());
        dto.setDisplayName(r.getDisplayName());
        dto.setNote(r.getNote());
        dto.setNamesList(namedList(r.getNamesList()));
        dto.setSourceList(namedList(r.getSourceList()));
        dto.setVerifyHash(r.getVerifyHash());
        dto.setIssuedAt(r.getIssuedAt() == null ? null : r.getIssuedAt().toString());
        return dto;
    }

    private List<Map<?, ?>> namedList(String json) {
        List<?> raw = JsonUtil.toList(json);
        List<Map<?, ?>> maps = new ArrayList<>();
        for (Object o : raw) {
            if (o instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<?, ?> m = (Map<?, ?>) o;
                maps.add(m);
            }
        }
        return maps;
    }

    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }

    /** Collections/objects are serialized to real JSON; plain strings pass through. */
    private static String asJsonField(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof String s) {
            return s;
        }
        return JsonUtil.toJson(o);
    }
    private static Long asLong(Object o) {
        if (o == null) return null;
        try { return Long.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
}