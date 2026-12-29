package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.common.MD5Util;
import com.wangping.red_wangping.entity.User;
import com.wangping.red_wangping.repository.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 用户注册 / 登录。
 * 普通用户：手机号 + 密码。
 * 管理员：手机号 + 密码 + 统一邀请码（admin）。
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /** 统一邀请码 */
    static final String ADMIN_INVITE_CODE = "admin";

    private final UserRepo userRepo;

    public UserController(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        String phone = str(body.get("phone"));
        String password = str(body.get("password"));
        String inviteCode = str(body.get("inviteCode"));
        String nickname = str(body.get("nickname"));

        if (phone == null || phone.isBlank() || password == null || password.isBlank()) {
            return bad("手机号和密码不能为空");
        }

        if (userRepo.existsByPhone(phone)) {
            return bad("该手机号已注册");
        }

        boolean isAdmin = ADMIN_INVITE_CODE.equals(inviteCode);
        User u = new User();
        u.setPhone(phone);
        u.setPasswordHash(MD5Util.md5(password));
        u.setNickname((nickname == null || nickname.isBlank()) ? maskedPhone(phone) : nickname);
        u.setRole(isAdmin ? "admin" : "user");
        u.setStatus("active");
        User saved = userRepo.save(u);
        return ResponseEntity.ok(okPayload(saved));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        String phone = str(body.get("phone"));
        String password = str(body.get("password"));
        String inviteCode = str(body.get("inviteCode"));
        String expectedRole = str(body.get("expectAdmin")); // "true" 表示想以管理员身份登录

        if (phone == null || phone.isBlank() || password == null || password.isBlank()) {
            return bad("手机号和密码不能为空");
        }

        Optional<User> opt = userRepo.findByPhone(phone);
        if (opt.isEmpty() || !opt.get().getPasswordHash().equalsIgnoreCase(MD5Util.md5(password))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(m("message", "手机号或密码错误"));
        }

        User u = opt.get();

        // 管理员身份：必须校验统一邀请码
        if (!"user".equals(u.getRole())) {
            if (!ADMIN_INVITE_CODE.equals(inviteCode)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(m("message", "管理员登录需要输入邀请码", "needInvite", true));
            }
        } else if ("true".equals(expectedRole)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(m("message", "该账号不是管理员", "needInvite", false));
        }

        return ResponseEntity.ok(okPayload(u));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@RequestParam String phone) {
        Optional<User> opt = userRepo.findByPhone(phone);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(m("message", "用户不存在"));
        }
        return ResponseEntity.ok(okPayload(opt.get()));
    }

    @GetMapping("/exists")
    public Map<String, Object> exists(@RequestParam String phone) {
        return m("exists", userRepo.existsByPhone(phone));
    }

    private Map<String, Object> okPayload(User u) {
        Map<String, Object> map = new HashMap<>();
        map.put("token", token(u));
        map.put("phone", u.getPhone());
        map.put("role", u.getRole());
        map.put("nickname", u.getNickname());
        map.put("isAdmin", !"user".equals(u.getRole()));
        return map;
    }

    private String token(User u) {
        return java.util.Base64.getEncoder().encodeToString((u.getPhone() + "." + System.currentTimeMillis()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String maskedPhone(String phone) {
        if (phone.length() < 4) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o).trim();
    }

    private static Map<String, Object> m(String k, Object v) {
        Map<String, Object> map = new HashMap<>();
        map.put(k, v);
        return map;
    }

    private static Map<String, Object> m(String k, Object v, String k2, Object v2) {
        Map<String, Object> map = new HashMap<>();
        map.put(k, v);
        map.put(k2, v2);
        return map;
    }

    private static ResponseEntity<Map<String, Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(m("message", msg));
    }
}