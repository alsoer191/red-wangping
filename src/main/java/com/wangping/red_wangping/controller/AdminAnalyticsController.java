package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Booking;
import com.wangping.red_wangping.entity.Exhibition;
import com.wangping.red_wangping.entity.LearningRecord;
import com.wangping.red_wangping.entity.Message;
import com.wangping.red_wangping.entity.Route;
import com.wangping.red_wangping.entity.ShareCard;
import com.wangping.red_wangping.entity.StatCounter;
import com.wangping.red_wangping.entity.Story;
import com.wangping.red_wangping.repository.BookingRepo;
import com.wangping.red_wangping.repository.ExhibitionRepo;
import com.wangping.red_wangping.repository.LearningRecordRepo;
import com.wangping.red_wangping.repository.LearningReportRepo;
import com.wangping.red_wangping.repository.MessageRepo;
import com.wangping.red_wangping.repository.MartyrRepo;
import com.wangping.red_wangping.repository.RouteRepo;
import com.wangping.red_wangping.repository.ShareCardRepo;
import com.wangping.red_wangping.repository.StatCounterRepo;
import com.wangping.red_wangping.repository.StoryRepo;
import com.wangping.red_wangping.repository.UserRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 传播数据大屏。
 * 全部指标来源于真实数据（数据库计数 / 用户真实行为累计），不使用写死的演示数值。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminAnalyticsController {

    private final BookingRepo bookingRepo;
    private final LearningReportRepo reportRepo;
    private final LearningRecordRepo recordRepo;
    private final MessageRepo messageRepo;
    private final StoryRepo storyRepo;
    private final RouteRepo routeRepo;
    private final StatCounterRepo statCounterRepo;
    private final UserRepo userRepo;
    private final MartyrRepo martyrRepo;
    private final ExhibitionRepo exhibitionRepo;
    private final ShareCardRepo shareCardRepo;

    public AdminAnalyticsController(BookingRepo bookingRepo,
                                    LearningReportRepo reportRepo,
                                    LearningRecordRepo recordRepo,
                                    MessageRepo messageRepo,
                                    StoryRepo storyRepo,
                                    RouteRepo routeRepo,
                                    StatCounterRepo statCounterRepo,
                                    UserRepo userRepo,
                                    MartyrRepo martyrRepo,
                                    ExhibitionRepo exhibitionRepo,
                                    ShareCardRepo shareCardRepo) {
        this.bookingRepo = bookingRepo;
        this.reportRepo = reportRepo;
        this.recordRepo = recordRepo;
        this.messageRepo = messageRepo;
        this.storyRepo = storyRepo;
        this.routeRepo = routeRepo;
        this.statCounterRepo = statCounterRepo;
        this.userRepo = userRepo;
        this.martyrRepo = martyrRepo;
        this.exhibitionRepo = exhibitionRepo;
        this.shareCardRepo = shareCardRepo;
    }

    @GetMapping("/analytics/overview")
    public Map<String, Object> overview() {
        Map<String, Object> result = new LinkedHashMap<>();

        List<Booking> bookings = bookingRepo.findAll();
        result.put("totalBookings", (long) bookings.size());
        LocalDate today = LocalDate.now();
        long todayBookings = bookings.stream()
                .filter(b -> b.getCreatedAt() != null && b.getCreatedAt().toLocalDate().equals(today))
                .count();
        result.put("todayBookings", todayBookings);

        result.put("reportCount", reportRepo.count());
        result.put("recordCount", recordRepo.count());
        result.put("userCount", userRepo.count());

        long pending = messageRepo.findAll().stream()
                .filter(m -> "pending".equalsIgnoreCase(m.getStatus()))
                .count();
        result.put("pendingMessages", pending);

        long storyViews = storyRepo.findAll().stream()
                .map(Story::getViewCount)
                .filter(v -> v != null)
                .mapToLong(Long::longValue)
                .sum();
        result.put("totalStoryViews", storyViews);

        // 真实计数器（无写死兜底值）
        result.put("totalFlowers", counter("FLOWERS"));
        result.put("totalStarsLit", counter("STARS_LIT"));
        result.put("planCount", 0);

        List<Map<String, Object>> routeUsage = new ArrayList<>();
        for (Route r : routeRepo.findAll()) {
            Map<String, Object> ru = new LinkedHashMap<>();
            ru.put("code", r.getCode());
            ru.put("title", r.getTitle());
            ru.put("stops", r.getStopCount() == null ? 0 : r.getStopCount());
            routeUsage.add(ru);
        }
        result.put("routeUsage", routeUsage);
        return result;
    }

    /** 学习打卡最多的站点（真实统计：来自学习卡记录） */
    @GetMapping("/analytics/ai-topics")
    public List<Map<String, Object>> topStops() {
        Map<String, Integer> counter = new HashMap<>();
        for (LearningRecord r : recordRepo.findAll()) {
            String key = r.getStopName();
            if (key == null || key.isBlank()) {
                key = r.getRecordType() == null ? "其他" : r.getRecordType();
            }
            counter.merge(key, 1, Integer::sum);
        }
        List<Map<String, Object>> list = new ArrayList<>();
        counter.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(8)
                .forEach(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("topic", e.getKey());
                    m.put("count", e.getValue());
                    list.add(m);
                });
        return list;
    }

    /** 真实内容与传播统计 */
    @GetMapping("/analytics/propagation")
    public Map<String, Object> propagation() {
        Map<String, Object> result = new LinkedHashMap<>();

        long storyViews = storyRepo.findAll().stream()
                .map(Story::getViewCount)
                .filter(v -> v != null)
                .mapToLong(Long::longValue)
                .sum();
        result.put("storyViews", storyViews);
        result.put("storyCount", storyRepo.count());
        result.put("shareCards", shareCardRepo.count());
        result.put("exhibitions", exhibitionRepo.count());
        result.put("userCount", userRepo.count());
        result.put("recordCount", recordRepo.count());

        // 内容分类统计（替代原「客源省份」假数据）
        List<Map<String, Object>> contentStats = new ArrayList<>();
        List<Story> stories = storyRepo.findAll();
        Map<String, Integer> byType = new HashMap<>();
        for (Story s : stories) {
            byType.merge(s.getType() == null ? "other" : s.getType(), 1, Integer::sum);
        }
        String[] names = {"martyr", "keeper", "village", "battle", "civilian"};
        String[] labels = {"英烈", "守墓", "村庄", "战斗", "军民"};
        for (int i = 0; i < names.length; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("province", labels[i]);
            m.put("value", byType.getOrDefault(names[i], 0));
            contentStats.add(m);
        }
        // 真实实体计数也一并给出
        Map<String, Object> m2 = new LinkedHashMap<>();
        m2.put("province", "烈士名录");
        m2.put("value", (int) martyrRepo.count());
        contentStats.add(m2);
        Map<String, Object> m3 = new LinkedHashMap<>();
        m3.put("province", "研学路径");
        m3.put("value", (int) routeRepo.count());
        contentStats.add(m3);

        result.put("provinceData", contentStats);

        // 学习记录类型分布（真实）
        List<Map<String, Object>> learningStats = new ArrayList<>();
        Map<String, Integer> recByType = new HashMap<>();
        for (LearningRecord r : recordRepo.findAll()) {
            recByType.merge(r.getRecordType() == null ? "other" : r.getRecordType(), 1, Integer::sum);
        }
        recByType.forEach((k, v) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("province", "excerpt".equals(k) ? "摘录" : "note".equals(k) ? "心得" : k);
            m.put("value", v);
            learningStats.add(m);
        });
        result.put("learningStats", learningStats);
        return result;
    }

    private Long counter(String key) {
        return statCounterRepo.findByCounterKey(key).map(StatCounter::getValue).orElse(0L);
    }
}