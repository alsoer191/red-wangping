package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Message;
import com.wangping.red_wangping.entity.StatCounter;
import com.wangping.red_wangping.repository.MessageRepo;
import com.wangping.red_wangping.repository.StatCounterRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UnknownMemorialController {

    private final StatCounterRepo statCounterRepo;
    private final MessageRepo messageRepo;

    public UnknownMemorialController(StatCounterRepo statCounterRepo, MessageRepo messageRepo) {
        this.statCounterRepo = statCounterRepo;
        this.messageRepo = messageRepo;
    }

    @GetMapping("/unknown/stats")
    public Map<String, Object> stats(@RequestParam(required = false) String userKey) {
        Map<String, Object> result = new HashMap<>();
        result.put("flowers", counter("FLOWERS", 1024L));
        result.put("starsLit", counter("STARS_LIT", 3217L));

        // 仅返回审核通过的留言，所有人可见
        List<Message> approved = messageRepo.findByStatusOrderByCreatedAtDesc("approved");
        List<Message> publicMsgs = new ArrayList<>();
        for (Message m : approved) {
            String t = m.getMsgType() == null ? "" : m.getMsgType().toLowerCase();
            // 留言 / 献花留言对外展示（点亮记录不展示文字）
            if ("message".equals(t) || "flower".equals(t)) {
                publicMsgs.add(m);
            }
        }
        result.put("approvedMessages", publicMsgs);
        result.put("messageCount", publicMsgs.size());

        // 当前账号今天是否已点亮 / 已献花（用于禁用按钮）
        String key = (userKey == null || userKey.isBlank()) ? "guest" : userKey;
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        result.put("litToday", messageRepo.existsByUserKeyAndMsgTypeAndCreatedAtGreaterThanEqual(key, "light", startOfDay));
        result.put("floweredToday", messageRepo.existsByUserKeyAndMsgTypeAndCreatedAtGreaterThanEqual(key, "flower", startOfDay));
        return result;
    }

    private Long counter(String key, long fallback) {
        return statCounterRepo.findByCounterKey(key).map(StatCounter::getValue).orElse(fallback);
    }
}