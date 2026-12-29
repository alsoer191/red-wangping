package com.wangping.red_wangping.repository;

import com.wangping.red_wangping.entity.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteSettingRepo extends JpaRepository<SiteSetting, String> {
}