package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.MD5Util;
import com.wangping.red_wangping.entity.AdminUser;
import com.wangping.red_wangping.repository.AdminUserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    private final AdminUserRepo adminUserRepo;

    public AdminAuthController(AdminUserRepo adminUserRepo) {
        this.adminUserRepo = adminUserRepo;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        String username = body.get("username") == null ? "" : String.valueOf(body.get("username"));
        String password = body.get("password") == null ? "" : String.valueOf(body.get("password"));

        Optional<AdminUser> opt = adminUserRepo.findByUsername(username);
        String passwordHash = MD5Util.md5(password);

        if (opt.isEmpty() || opt.get().getPasswordHash() == null
                || !opt.get().getPasswordHash().equalsIgnoreCase(passwordHash)) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "用户名或密码错误");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        AdminUser user = opt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("token", username + "-" + System.nanoTime());
        result.put("role", user.getRole());
        result.put("displayName", user.getDisplayName());
        result.put("username", user.getUsername());
        return ResponseEntity.ok(result);
    }
}