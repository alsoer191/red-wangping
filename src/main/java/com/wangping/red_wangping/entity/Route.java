package com.wangping.red_wangping.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "route")
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 32)
    private String theme;

    // JSON text
    @Column(name = "spirit_keywords", columnDefinition = "TEXT")
    private String spiritKeywords;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String audiences;

    @Column(name = "duration_min", nullable = false)
    private Integer durationMin;

    @Column(name = "walk_distance_km", nullable = false)
    private BigDecimal walkDistanceKm = BigDecimal.ZERO;

    @Column(name = "is_accessible", nullable = false)
    private Boolean isAccessible = false;

    @Column(length = 1024)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 512)
    private String cover;

    @Column(name = "stop_count", nullable = false)
    private Integer stopCount = 0;

    @Column(length = 16)
    private String status = "published";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getSpiritKeywords() { return spiritKeywords; }
    public void setSpiritKeywords(String spiritKeywords) { this.spiritKeywords = spiritKeywords; }
    public String getAudiences() { return audiences; }
    public void setAudiences(String audiences) { this.audiences = audiences; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public BigDecimal getWalkDistanceKm() { return walkDistanceKm; }
    public void setWalkDistanceKm(BigDecimal walkDistanceKm) { this.walkDistanceKm = walkDistanceKm; }
    public Boolean getIsAccessible() { return isAccessible; }
    public void setIsAccessible(Boolean isAccessible) { this.isAccessible = isAccessible; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }
    public Integer getStopCount() { return stopCount; }
    public void setStopCount(Integer stopCount) { this.stopCount = stopCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}