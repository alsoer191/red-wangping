-- ============================================================
-- 红韵王坪 · 数据库初始化脚本
-- 设计稿 2-设计稿.md v3.0 / 3-网站制作规格.md v2.0
-- MySQL 8+ / 端口 3306 / 用户 root / 密码 123456
-- ============================================================

CREATE DATABASE IF NOT EXISTS red_wangping
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE red_wangping;

-- ------------------------------------------------------------
-- 用户（手机号+密码登录；管理员需要邀请码）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  phone         VARCHAR(20)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  nickname      VARCHAR(64)  NULL,
  role          VARCHAR(32)  NOT NULL DEFAULT 'user', -- user / admin / super
  status        VARCHAR(16)  NOT NULL DEFAULT 'active',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 管理员账号
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  username      VARCHAR(64)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  display_name  VARCHAR(64)  NOT NULL DEFAULT '',
  role          VARCHAR(32)  NOT NULL DEFAULT 'editor', -- super / editor / auditor / route_editor
  status        VARCHAR(16)  NOT NULL DEFAULT 'active',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 烈士 (martyr)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS martyr (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  name           VARCHAR(128) NOT NULL,
  gender         VARCHAR(16)  NOT NULL DEFAULT 'unknown',
  birth_year     INT          NULL,
  death_year     INT          NULL,
  native_place   VARCHAR(255) NULL,
  unit           VARCHAR(255) NULL,
  rank_title     VARCHAR(128) NULL,
  cemetery_area  VARCHAR(255) NULL,
  epitaph        TEXT         NULL,
  bio            TEXT         NULL,
  photo          VARCHAR(512) NULL,
  is_unknown     TINYINT(1)   NOT NULL DEFAULT 0,
  sources        TEXT         NULL, -- JSON array [{title,page,archiveNo,url}]
  authorization  VARCHAR(16)  NOT NULL DEFAULT 'pending', -- authorized / pending / restricted
  status         VARCHAR(16)  NOT NULL DEFAULT 'draft', -- draft / published / offline
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_martyr_unknown (is_unknown),
  KEY idx_martyr_status (status),
  KEY idx_martyr_native (native_place)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 故事 (story)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS story (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  type              VARCHAR(16)  NOT NULL, -- martyr / battle / civilian / keeper / village
  title             VARCHAR(255) NOT NULL,
  summary           VARCHAR(1024) NULL,
  content           TEXT         NULL,
  cover_image       VARCHAR(512) NULL,
  audio_url         VARCHAR(512) NULL,
  audio_transcript  TEXT         NULL,
  read_minutes      INT          NOT NULL DEFAULT 3,
  images            TEXT         NULL, -- JSON array
  sources           TEXT         NULL, -- JSON array [{title,page,url}]
  related_route_ids TEXT         NULL, -- JSON array
  related_martyr_ids TEXT        NULL, -- JSON array
  authorization     VARCHAR(16)  NOT NULL DEFAULT 'pending',
  status            VARCHAR(16)  NOT NULL DEFAULT 'draft', -- draft / reviewing / published / offline
  view_count        BIGINT       NOT NULL DEFAULT 0,
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_story_type (type),
  KEY idx_story_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 地标 (landmark) —— 云上陵园 3D 沙盘
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS landmark (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  name          VARCHAR(128) NOT NULL,
  position_json VARCHAR(255) NULL, -- {x,y,z}
  description   TEXT        NULL,
  category      VARCHAR(32) NOT NULL DEFAULT 'site',
  story_ids     TEXT        NULL,
  route_ids     TEXT        NULL,
  sort_order    INT         NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_landmark_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 研学路径 (route)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS route (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  code            VARCHAR(32)  NOT NULL, -- R01..R05
  title           VARCHAR(255) NOT NULL,
  theme           VARCHAR(32)  NOT NULL, -- martyr / hospital / slogan / keeper / comprehensive
  spirit_keywords TEXT         NULL, -- JSON array
  audiences       TEXT         NULL, -- JSON array
  duration_min    INT          NOT NULL,
  walk_distance_km DECIMAL(6,2) NOT NULL DEFAULT 0,
  is_accessible   TINYINT(1)   NOT NULL DEFAULT 0,
  summary         VARCHAR(1024) NULL,
  description     TEXT         NULL,
  cover           VARCHAR(512) NULL,
  stop_count      INT          NOT NULL DEFAULT 0,
  status          VARCHAR(16)  NOT NULL DEFAULT 'published',
  PRIMARY KEY (id),
  UNIQUE KEY uk_route_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 站点 / 学习卡 (route_stop)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS route_stop (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  route_id       BIGINT       NOT NULL,
  sort_order     INT          NOT NULL DEFAULT 0,
  landmark_id    BIGINT       NULL,
  name           VARCHAR(128) NOT NULL,
  stay_min       INT          NOT NULL DEFAULT 20,
  spirit_keyword VARCHAR(64)  NULL,
  learning_goal  TEXT         NULL,
  source_content TEXT         NULL,   -- 史料原文
  sources        TEXT         NULL,   -- JSON 出处
  question       TEXT         NULL,
  audio_url      VARCHAR(512) NULL,
  story_ids      TEXT         NULL,
  versions       TEXT         NULL,   -- JSON 分龄版本 {primary:{goal,question},...}
  PRIMARY KEY (id),
  KEY idx_stop_route (route_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 学习记录 (learning_record)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS learning_record (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_key   VARCHAR(64)  NOT NULL DEFAULT 'guest',
  route_id   BIGINT       NULL,
  route_code VARCHAR(32)  NULL,
  stop_id    BIGINT       NULL,
  stop_name  VARCHAR(128) NULL,
  record_type VARCHAR(16) NOT NULL, -- excerpt / note / photo / star
  content    TEXT         NULL,
  photo_url  VARCHAR(512) NULL,
  synced     TINYINT(1)   NOT NULL DEFAULT 1,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_record_user (user_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 学习报告 (learning_report)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS learning_report (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  code          VARCHAR(32)  NOT NULL, -- WP-2026-XXXX
  user_key      VARCHAR(64)  NOT NULL DEFAULT 'guest',
  route_code    VARCHAR(32)  NULL,
  route_title   VARCHAR(255) NULL,
  stops_visited INT          NOT NULL DEFAULT 0,
  stops_total   INT          NOT NULL DEFAULT 0,
  display_name  VARCHAR(64)  NULL,
  note          TEXT         NULL,
  names_list    TEXT         NULL, -- JSON 记下的名字
  source_list   TEXT         NULL, -- JSON 史料来源
  verify_hash   VARCHAR(128) NULL,
  issued_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_report_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 故事卡 (share_card)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS share_card (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  template   VARCHAR(16)  NOT NULL, -- name / quote / route
  story_id   BIGINT       NULL,
  martyr_id  BIGINT       NULL,
  route_id   BIGINT       NULL,
  title      VARCHAR(255) NOT NULL,
  quote      TEXT         NULL,
  source     VARCHAR(512) NULL,
  card_hash  VARCHAR(128) NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 线上主题展 (exhibition)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS exhibition (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  title            VARCHAR(255) NOT NULL,
  subtitle         VARCHAR(255) NULL,
  theme            VARCHAR(16)  NOT NULL, -- names / stars / keeper
  cover            VARCHAR(512) NULL,
  sections         TEXT         NULL, -- JSON array
  related_story_ids TEXT        NULL,
  status           VARCHAR(16)  NOT NULL DEFAULT 'published',
  view_count       BIGINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 留言 / 献花 / 纠错 (message)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS message (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  user_key   VARCHAR(64)  NULL,
  msg_type   VARCHAR(16)  NOT NULL, -- flower / light / message / correction
  content    TEXT         NULL,
  target_id  VARCHAR(64)  NULL,
  target_name VARCHAR(128) NULL,
  flower_type VARCHAR(32) NULL, -- white_chrysanthemum / pine
  status     VARCHAR(16)  NOT NULL DEFAULT 'pending', -- pending / approved / rejected / hidden
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  audited_by VARCHAR(64)  NULL,
  PRIMARY KEY (id),
  KEY idx_msg_type (msg_type),
  KEY idx_msg_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- AI 史料片段 (ai_source) —— RAG 语料
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ai_source (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  title         VARCHAR(255) NOT NULL,
  content       TEXT         NOT NULL,
  source        VARCHAR(512) NULL,
  page          VARCHAR(64)  NULL,
  authorization VARCHAR(16)  NOT NULL DEFAULT 'authorized',
  category      VARCHAR(32)  NOT NULL DEFAULT 'general',
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_aisource_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 团队预约 (booking)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS booking (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  team_name  VARCHAR(255) NULL,
  real_name  VARCHAR(64)  NULL,
  contact    VARCHAR(128) NULL,
  book_date  DATE         NULL,
  group_size VARCHAR(32)  NULL,
  route_code VARCHAR(32)  NULL,
  route_title VARCHAR(255) NULL,
  remark     TEXT         NULL,
  status     VARCHAR(16)  NOT NULL DEFAULT 'pending',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 站点配置 (site_setting)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS site_setting (
  setting_key   VARCHAR(128) NOT NULL,
  setting_value TEXT         NULL,
  PRIMARY KEY (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- 首页统计 / 大屏计数
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS stat_counter (
  counter_key VARCHAR(64) NOT NULL,
  value       BIGINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (counter_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;