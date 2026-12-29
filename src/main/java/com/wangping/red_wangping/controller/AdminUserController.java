package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.User;
import com.wangping.red_wangping.repository.UserRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 后台：注册用户列表（真实数据） */
@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final UserRepo userRepo;

    public AdminUserController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users() {
        List<User> all = userRepo.findAll();
        List<Map<String, Object>> out = new ArrayList<>();
        for (User u : all) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.getId());
            row.put("phone", u.getPhone());
            row.put("nickname", u.getNickname());
            row.put("role", u.getRole());
            row.put("status", u.getStatus());
            row.put("createdAt", u.getCreatedAt() == null ? null : u.getCreatedAt().toString());
            out.add(row);
        }
        return out;
    }
}