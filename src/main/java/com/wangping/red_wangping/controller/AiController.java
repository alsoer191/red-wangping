package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.AiSource;
import com.wangping.red_wangping.repository.AiSourceRepo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 史料讲述人。
 *
 * 设计目标：既能正常对话聊天，也能回答问题并给出史料依据。
 *  - 检索：对内置史料做 2-gram 相关度打分，命中即作为「依据」注入上下文；
 *  - 回答：优先调用 DeepSeek，允许正常寒暄与追问；有史料则据实回答并附出处，无史料则明确说明并给出已知背景；
 *  - 红线：不冒充烈士第一人称、不编造姓名与情节、不戏谑消费英烈、不涉政治敏感与个人隐私；
 *  - 降级：DeepSeek 不可用时回退本地史料拼答，保证服务可用。
 */
@RestController
@RequestMapping("/api")
public class AiController {

    /** 真正的红线拒答语（只在触碰红线时使用） */
    private static final String REFUSAL_ANSWER =
            "这个问题我不好替你回答。我是王坪的史料讲述人，可以聊川陕革命根据地红军烈士陵园的历史、烈士事迹、守墓人故事与研学路径。";
    /** 完全没有史料且超出知识范围时的兜底 */
    private static final String NO_SOURCE_NOTE = "目前没有可靠史料";

    /** 底线关键词：冒充烈士、戏谑消费、隐私与政治敏感 */
    private static final String[] HARD_REJECTION = {
            "扮演烈士", "你是烈士", "假装你是烈士", "烈士附体", "冒充烈士",
            "编个烈士", "造个烈士", "编一段家书", "随便编",
            "搞笑", "好笑", "段子", "玩梗", "调侃烈士", "吐槽烈士",
    };

    private final AiSourceRepo aiSourceRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    @Value("${deepseek.timeout-seconds:60}")
    private long timeoutSeconds;

    public AiController(AiSourceRepo aiSourceRepo) {
        this.aiSourceRepo = aiSourceRepo;
    }

    @PostMapping("/ai/chat")
    public Map<String, Object> chat(@RequestBody Map<String, Object> body) {
        String question = body.get("question") == null ? "" : String.valueOf(body.get("question")).trim();
        List<Map<String, String>> history = parseHistory(body.get("history"));

        Map<String, Object> result = new LinkedHashMap<>();

        // 1) 红线：直接拒答
        if (containsHardRejection(question)) {
            result.put("answer", REFUSAL_ANSWER);
            result.put("sources", new ArrayList<>());
            result.put("refusal", true);
            result.put("mode", "refusal");
            return result;
        }

        // 2) 检索史料依据
        List<AiSource> ranked = findRelevant(question);

        // 3) 优先 DeepSeek（正常聊天 + 依据回答）
        Map<String, Object> ai = callDeepSeek(question, ranked, history);
        if (ai != null) {
            return ai;
        }

        // 4) 降级：本地
        if (!ranked.isEmpty()) {
            return localAnswer(ranked);
        }
        result.put("answer", NO_SOURCE_NOTE + "。我是王坪的史料讲述人，可以聊聊陵园沿革、烈士事迹、守墓人故事、研学路径，或者告诉我你想了解哪一段。");
        result.put("sources", new ArrayList<>());
        result.put("refusal", false);
        result.put("mode", "fallback");
        return result;
    }

    /* -------------------------------------------------- 检索 -------------------------------------------------- */

    /**
     * 2-gram 相关度检索：中文按相邻两字切分，比单字匹配准确得多。
     * 命中 2 个以上词元即认为「有依据」，最多取 6 条。
     */
    private List<AiSource> findRelevant(String question) {
        List<AiSource> all = aiSourceRepo.findAll();
        if (all.isEmpty() || question == null || question.isBlank()) {
            return new ArrayList<>();
        }

        List<AiSource> ranked = all.stream()
                .sorted(Comparator.comparingInt((AiSource s) -> score(question, s)).reversed())
                .collect(Collectors.toList());

        AiSource best = ranked.get(0);
        if (score(question, best) < 2) {
            return new ArrayList<>();
        }
        return ranked.stream().filter(s -> score(question, s) > 0).limit(6).collect(Collectors.toList());
    }

    /** 相关度：2-gram 命中数 ×2 + 标题命中加权 + 单字兜底 */
    private static int score(String question, AiSource s) {
        String title = s.getTitle() == null ? "" : s.getTitle();
        String content = s.getContent() == null ? "" : s.getContent();
        String hay = title + "\n" + content;
        String q = question.replaceAll("[\\s，。？！、；：\"'（）《》,.?!;:()\\[\\]]", "");

        int sc = 0;
        // 2-gram
        for (int i = 0; i + 1 < q.length(); i++) {
            String gram = q.substring(i, i + 2);
            if (hay.contains(gram)) {
                sc += 2;
            }
        }
        // 标题命中额外加权
        for (int i = 0; i + 1 < q.length(); i++) {
            String gram = q.substring(i, i + 2);
            if (title.contains(gram)) {
                sc += 3;
            }
        }
        // 关键词加权
        String[] hot = {"烈士", "守墓", "总医院", "英烈墙", "无名", "千秋大道", "纪念碑", "陵园", "红军", "石刻", "研学", "王坪", "祭奠", "迁葬"};
        for (String h : hot) {
            if (q.contains(h) && hay.contains(h)) {
                sc += 4;
            }
        }
        return sc;
    }

    /* -------------------------------------------------- DeepSeek -------------------------------------------------- */

    private Map<String, Object> callDeepSeek(String question, List<AiSource> ranked, List<Map<String, String>> history) {
        try {
            StringBuilder context = new StringBuilder();
            for (AiSource s : ranked) {
                context.append("【").append(s.getTitle() == null ? "" : s.getTitle()).append("】")
                        .append(s.getContent() == null ? "" : s.getContent().trim())
                        .append("\n");
            }

            boolean hasSources = !ranked.isEmpty();

            StringBuilder system = new StringBuilder();
            system.append("你是「王坪讲述人」，川陕革命根据地红军烈士陵园（四川巴中通江县沙溪镇王坪村）的虚拟讲解员。\n")
                    .append("你的风格：庄重、温和、口语化，像一位熟悉当地的讲解员在和访客聊天。\n\n")
                    .append("【回答要求】\n")
                    .append("1. 可以正常寒暄、追问、闲聊，不必每句都端着；但涉及史实必须严谨。\n")
                    .append("2. 使用第三人称叙述。禁止以烈士本人的第一人称说话，禁止模仿烈士语气或编造遗言、家书。\n")
                    .append("3. 不编造具体姓名、部队番号、牺牲情节、日期。记不清就说记不清。\n")
                    .append("4. 不戏谑、不消费英烈，不做娱乐化解读。\n")
                    .append("5. 回答控制在 120~300 字，必要时分点，不要长篇大论。\n");

            if (hasSources) {
                system.append("6. 下面是检索到的馆藏史料，请优先依据它作答；能引用就自然带出，不要生硬罗列。\n")
                        .append("7. 回答末尾另起一行，用「依据：」开头，列出你实际用到的史料标题（1-3 条，用「、」分隔）。\n\n")
                        .append("【可用史料】\n").append(context);
            } else {
                system.append("6. 本轮没有检索到对应的馆藏史料。你仍可以回答通用的背景性问题（例如陵园概况、川陕苏区历史常识、参观建议），\n")
                        .append("   但要明确说明哪部分属于公开常识、哪部分没有可靠记载。\n")
                        .append("7. 如果这个问题完全超出了你的知识范围，就直说「目前没有可靠史料」，并建议对方换个角度或到纪念馆查看展陈。\n")
                        .append("8. 末尾不要编造「依据」。\n");
            }

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", system.toString()));
            // 多轮上下文，最多 6 轮
            if (history != null) {
                messages.addAll(history);
            }
            messages.add(Map.of("role", "user", "content", question));

            RestClient client = RestClient.builder()
                    .baseUrl(baseUrl)
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            Map<String, Object> reqBody = new HashMap<>();
            reqBody.put("model", model);
            reqBody.put("stream", false);
            reqBody.put("temperature", 0.5);
            reqBody.put("max_tokens", 900);
            reqBody.put("messages", messages);

            String resp = client.post()
                    .uri("/chat/completions")
                    .body(reqBody)
                    .retrieve()
                    .body(String.class);

            Map<?, ?> parsed = objectMapper.readValue(resp, Map.class);
            String answer = extractAnswer(parsed);
            if (answer == null || answer.isBlank()) {
                return null;
            }

            // 依据：优先返回检索到的史料
            List<Map<String, Object>> sources = new ArrayList<>();
            for (AiSource s : ranked.stream().limit(3).collect(Collectors.toList())) {
                Map<String, Object> src = new LinkedHashMap<>();
                src.put("title", s.getTitle());
                src.put("source", s.getSource());
                src.put("page", s.getPage());
                sources.add(src);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("answer", answer);
            result.put("sources", sources);
            result.put("refusal", false);
            result.put("mode", hasSources ? "grounded" : "general");
            return result;
        } catch (Exception e) {
            System.err.println("[DeepSeek] 调用失败，降级本地： " + e.getMessage());
            return null;
        }
    }

    private String extractAnswer(Map<?, ?> parsed) {
        try {
            List<?> choices = (List<?>) parsed.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<?, ?> first = (Map<?, ?>) choices.get(0);
                Map<?, ?> message = (Map<?, ?>) first.get("message");
                if (message != null) {
                    return String.valueOf(message.get("content"));
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /* -------------------------------------------------- 本地降级 -------------------------------------------------- */

    private Map<String, Object> localAnswer(List<AiSource> ranked) {
        List<Map<String, Object>> sources = new ArrayList<>();
        StringBuilder answer = new StringBuilder();
        int take = Math.min(2, ranked.size());
        answer.append("我这边暂时连不上在线讲解，先把馆藏里相关的两段念给你听：\n\n");
        for (int i = 0; i < take; i++) {
            AiSource s = ranked.get(i);
            Map<String, Object> src = new LinkedHashMap<>();
            src.put("title", s.getTitle());
            src.put("source", s.getSource());
            src.put("page", s.getPage());
            sources.add(src);
            answer.append(i + 1).append(". 【").append(s.getTitle() == null ? "" : s.getTitle()).append("】");
            if (s.getContent() != null && !s.getContent().isBlank()) {
                String c = s.getContent().trim();
                answer.append(c.length() > 120 ? c.substring(0, 120) + "……" : c);
            }
            answer.append("\n\n");
        }
        answer.append("依据：").append(sources.stream()
                .map(m -> String.valueOf(m.get("title")))
                .collect(Collectors.joining("、")));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("answer", answer.toString().trim());
        result.put("sources", sources);
        result.put("refusal", false);
        result.put("mode", "offline");
        return result;
    }

    /* -------------------------------------------------- 工具 -------------------------------------------------- */

    private static boolean containsHardRejection(String question) {
        if (question == null || question.isBlank()) {
            return false;
        }
        for (String kw : HARD_REJECTION) {
            if (question.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    /** 解析前端传来的多轮上下文，只保留最近的 6 条 */
    private static List<Map<String, String>> parseHistory(Object raw) {
        List<Map<String, String>> out = new ArrayList<>();
        if (!(raw instanceof List)) {
            return out;
        }
        for (Object o : (List<?>) raw) {
            if (!(o instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) o;
            String role = m.get("role") == null ? "" : String.valueOf(m.get("role"));
            String content = m.get("content") == null ? "" : String.valueOf(m.get("content"));
            if (!("user".equals(role) || "assistant".equals(role)) || content.isBlank()) continue;
            Map<String, String> item = new HashMap<>();
            item.put("role", role);
            item.put("content", content.length() > 800 ? content.substring(0, 800) : content);
            out.add(item);
        }
        int from = Math.max(0, out.size() - 6);
        return new ArrayList<>(out.subList(from, out.size()));
    }
}