package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Message;
import com.wangping.red_wangping.entity.StatCounter;
import com.wangping.red_wangping.repository.MessageRepo;
import com.wangping.red_wangping.repository.StatCounterRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 献花 / 点亮红星 / 留言 / 纠错。
 * 规则：
 *  - 点亮红星、献花：同一账号每天各限 1 次，数量实时累加，所有人可见。
 *  - 留言、纠错：提交后为 pending 状态，须管理员审核通过后才会公开展示。
 */
@RestController
@RequestMapping("/api")
public class MessageController {

    private static final String TYPE_LIGHT = "light";
    private static final String TYPE_FLOWER = "flower";
    private static final String TYPE_MESSAGE = "message";
    private static final String TYPE_CORRECTION = "correction";

    private final MessageRepo messageRepo;
    private final StatCounterRepo statCounterRepo;
    private final com.wangping.red_wangping.repository.UserRepo userRepo;

    public MessageController(MessageRepo messageRepo,
                             StatCounterRepo statCounterRepo,
                             com.wangping.red_wangping.repository.UserRepo userRepo) {
        this.messageRepo = messageRepo;
        this.statCounterRepo = statCounterRepo;
        this.userRepo = userRepo;
    }

    @PostMapping("/messages")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String userKey = asString(body.get("userKey"));
        String msgTypeRaw = asString(body.get("msgType"));
        String msgType = msgTypeRaw == null ? TYPE_MESSAGE : msgTypeRaw.toLowerCase();

        if (userKey == null || userKey.isBlank()) {
            userKey = "guest";
        }

        // —— 点亮 / 献花必须登录 ——
        if (TYPE_LIGHT.equals(msgType) || TYPE_FLOWER.equals(msgType)) {
            if (!userRepo.existsByPhone(userKey)) {
                Map<String, Object> res = new HashMap<>();
                res.put("needLogin", true);
                res.put("message", "请先登录后再" + (TYPE_LIGHT.equals(msgType) ? "点亮红星" : "献花"));
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
            }
        }

        // —— 每天一次的限制（点亮 / 献花） ——
        if (TYPE_LIGHT.equals(msgType) || TYPE_FLOWER.equals(msgType)) {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            boolean done = messageRepo.existsByUserKeyAndMsgTypeAndCreatedAtGreaterThanEqual(userKey, msgType, startOfDay);
            if (done) {
                Map<String, Object> res = new HashMap<>();
                res.put("alreadyToday", true);
                res.put("message", TYPE_LIGHT.equals(msgType) ? "今天已经点亮过了，明天再来" : "今天已经献过花了，明天再来");
                res.put("starsLit", counterValue("STARS_LIT"));
                res.put("flowers", counterValue("FLOWERS"));
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(res);
            }
        }

        Message m = new Message();
        m.setUserKey(userKey);
        m.setMsgType(msgType);
        m.setContent(asString(body.get("content")));
        m.setTargetId(asString(body.get("targetId")));
        m.setTargetName(asString(body.get("targetName")));
        m.setFlowerType(asString(body.get("flowerType")));

        if (TYPE_FLOWER.equals(msgType)) {
            // 献花计数立即累加，所有人可见
            m.setStatus("approved");
            incrementCounter("FLOWERS");
        } else if (TYPE_LIGHT.equals(msgType)) {
            m.setStatus("approved");
            incrementCounter("STARS_LIT");
        } else if (TYPE_CORRECTION.equals(msgType)) {
            m.setStatus("pending");
        } else {
            // 留言：必须管理员审核后才展示
            m.setStatus("pending");
        }

        Message saved = messageRepo.save(m);

        Map<String, Object> res = new HashMap<>();
        res.put("saved", saved);
        res.put("status", saved.getStatus());
        res.put("alreadyToday", false);
        res.put("starsLit", counterValue("STARS_LIT"));
        res.put("flowers", counterValue("FLOWERS"));
        if ("pending".equals(saved.getStatus())) {
            res.put("message", "已提交，待管理员审核通过后展示");
        }
        return ResponseEntity.ok(res);
    }

    /** 已审核通过的留言（用于公开展示与滚动） */
    @GetMapping("/messages/approved")
    public List<Message> approved() {
        return messageRepo.findByStatusOrderByCreatedAtDesc("approved");
    }

    private long counterValue(String key) {
        return statCounterRepo.findByCounterKey(key)
                .map(StatCounter::getValue)
                .orElse(0L);
    }

    private void incrementCounter(String key) {
        StatCounter counter = statCounterRepo.findByCounterKey(key)
                .orElseGet(() -> {
                    StatCounter c = new StatCounter();
                    c.setCounterKey(key);
                    c.setValue(0L);
                    return c;
                });
        counter.setValue(counter.getValue() == null ? 1L : counter.getValue() + 1);
        statCounterRepo.save(counter);
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}