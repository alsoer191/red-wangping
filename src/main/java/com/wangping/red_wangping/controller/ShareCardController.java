package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.ShareCard;
import com.wangping.red_wangping.repository.ShareCardRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api")
public class ShareCardController {

    private final ShareCardRepo shareCardRepo;

    public ShareCardController(ShareCardRepo shareCardRepo) {
        this.shareCardRepo = shareCardRepo;
    }

    @PostMapping("/share-cards")
    public ShareCard create(@RequestBody Map<String, Object> body) {
        ShareCard card = new ShareCard();
        card.setTemplate(asString(body.get("template")));
        card.setStoryId(asLong(body.get("storyId")));
        card.setMartyrId(asLong(body.get("martyrId")));
        card.setRouteId(asLong(body.get("routeId")));
        card.setTitle(asString(body.get("title")));
        card.setQuote(asString(body.get("quote")));
        card.setSource(asString(body.get("source")));
        card.setCardHash(genHash());
        return shareCardRepo.save(card);
    }

    @GetMapping("/share-cards/{id}")
    public ShareCard detail(@PathVariable String id) {
        // Try numeric id first, then cardHash.
        try {
            Long numeric = Long.valueOf(id);
            Optional<ShareCard> byId = shareCardRepo.findById(numeric);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (NumberFormatException ignored) {
            // fall through to hash lookup
        }
        return shareCardRepo.findByCardHash(id).orElse(null);
    }

    private static String genHash() {
        return "SC" + System.currentTimeMillis() + ThreadLocalRandom.current().nextLong(1000, 9999);
    }

    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }
    private static Long asLong(Object o) {
        if (o == null) return null;
        try { return Long.valueOf(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
}