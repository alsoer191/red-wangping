package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.Booking;
import com.wangping.red_wangping.repository.BookingRepo;
import com.wangping.red_wangping.repository.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 团队预约。
 * 规则：必须登录账号；必须填写真实姓名与联系电话。
 */
@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingRepo bookingRepo;
    private final UserRepo userRepo;

    public BookingController(BookingRepo bookingRepo, UserRepo userRepo) {
        this.bookingRepo = bookingRepo;
        this.userRepo = userRepo;
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String userKey = asString(body.get("userKey"));
        if (userKey == null || userKey.isBlank()) {
            userKey = "guest";
        }

        // 1) 必须登录
        if (!userRepo.existsByPhone(userKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(err("请先登录后再预约", true));
        }

        String realName = asString(body.get("realName"));
        String contact = asString(body.get("contact"));

        // 2) 必填校验
        if (realName == null || realName.isBlank()) {
            return ResponseEntity.badRequest().body(err("请填写真实姓名", false));
        }
        if (contact == null || !contact.trim().matches("^1\\d{10}$")) {
            return ResponseEntity.badRequest().body(err("请填写正确的 11 位手机号", false));
        }

        Booking booking = new Booking();
        booking.setTeamName(asString(body.get("teamName")));
        booking.setRealName(realName.trim());
        booking.setContact(contact.trim());
        booking.setBookDate(asDate(body.get("bookDate")));
        booking.setGroupSize(asString(body.get("groupSize")));
        booking.setRouteCode(asString(body.get("routeCode")));
        booking.setRouteTitle(asString(body.get("routeTitle")));
        booking.setRemark(asString(body.get("remark")));
        booking.setStatus("pending");
        return ResponseEntity.ok(bookingRepo.save(booking));
    }

    @GetMapping("/admin/bookings")
    public List<Booking> adminList() {
        return bookingRepo.findAll();
    }

    /** 后台更新预约状态（pending / confirmed / done / cancelled） */
    @org.springframework.web.bind.annotation.PutMapping("/admin/bookings/{id}")
    public ResponseEntity<?> updateStatus(@org.springframework.web.bind.annotation.PathVariable Long id,
                                          @RequestBody Map<String, Object> body) {
        return bookingRepo.findById(id).map(b -> {
            String status = asString(body.get("status"));
            if (status != null && !status.isBlank()) {
                b.setStatus(status);
                bookingRepo.save(b);
            }
            return ResponseEntity.ok(b);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static Map<String, Object> err(String msg, boolean needLogin) {
        Map<String, Object> m = new HashMap<>();
        m.put("message", msg);
        m.put("needLogin", needLogin);
        return m;
    }

    private static String asString(Object o) { return o == null ? null : String.valueOf(o); }

    private static LocalDate asDate(Object o) {
        if (o == null) return null;
        try { return LocalDate.parse(String.valueOf(o)); } catch (DateTimeParseException e) { return null; }
    }
}