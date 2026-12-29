package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Message;
import com.wangping.red_wangping.repository.MessageRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminMessageController {

    private final MessageRepo messageRepo;

    public AdminMessageController(MessageRepo messageRepo) {
        this.messageRepo = messageRepo;
    }

    @GetMapping("/messages")
    public List<Message> list() {
        return messageRepo.findAllByOrderByCreatedAtDesc();
    }

    @PutMapping("/messages/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Optional<Message> opt = messageRepo.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Message m = opt.get();
        if (body.get("status") != null) {
            m.setStatus(String.valueOf(body.get("status")));
        }
        if (body.get("auditedBy") != null) {
            m.setAuditedBy(String.valueOf(body.get("auditedBy")));
        }
        return ResponseEntity.ok(messageRepo.save(m));
    }

    @PostMapping("/messages/{id}/delete")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        messageRepo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("ok", true);
        return ResponseEntity.ok(result);
    }
}