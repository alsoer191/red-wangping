package com.wangping.red_wangping.controller;

import com.wangping.red_wangping.entity.SiteSetting;
import com.wangping.red_wangping.repository.SiteSettingRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminSettingController {

    private final SiteSettingRepo siteSettingRepo;

    public AdminSettingController(SiteSettingRepo siteSettingRepo) {
        this.siteSettingRepo = siteSettingRepo;
    }

    @GetMapping("/settings")
    public Map<String, Object> list() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (SiteSetting s : siteSettingRepo.findAll()) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    @PutMapping("/settings")
    public Map<String, Object> upsert(@RequestBody Map<String, String> body) {
        Map<String, Object> saved = new LinkedHashMap<>();
        body.forEach((key, value) -> {
            SiteSetting setting = siteSettingRepo.findById(key).orElseGet(() -> {
                SiteSetting s = new SiteSetting();
                s.setSettingKey(key);
                return s;
            });
            setting.setSettingValue(value);
            SiteSetting persisted = siteSettingRepo.save(setting);
            saved.put(persisted.getSettingKey(), persisted.getSettingValue());
        });
        return saved;
    }
}