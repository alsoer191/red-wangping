package com.wangping.red_wangping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_report")
public class LearningReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(name = "user_key", nullable = false, length = 64)
    private String userKey = "guest";

    @Column(name = "route_code", length = 32)
    private String routeCode;

    @Column(name = "route_title", length = 255)
    private String routeTitle;

    @Column(name = "stops_visited", nullable = false)
    private Integer stopsVisited = 0;

    @Column(name = "stops_total", nullable = false)
    private Integer stopsTotal = 0;

    @Column(name = "display_name", length = 64)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String note;

    // JSON text
    @Column(name = "names_list", columnDefinition = "TEXT")
    private String namesList;

    // JSON text
    @Column(name = "source_list", columnDefinition = "TEXT")
    private String sourceList;

    @Column(name = "verify_hash", length = 128)
    private String verifyHash;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getUserKey() { return userKey; }
    public void setUserKey(String userKey) { this.userKey = userKey; }
    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
    public String getRouteTitle() { return routeTitle; }
    public void setRouteTitle(String routeTitle) { this.routeTitle = routeTitle; }
    public Integer getStopsVisited() { return stopsVisited; }
    public void setStopsVisited(Integer stopsVisited) { this.stopsVisited = stopsVisited; }
    public Integer getStopsTotal() { return stopsTotal; }
    public void setStopsTotal(Integer stopsTotal) { this.stopsTotal = stopsTotal; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getNamesList() { return namesList; }
    public void setNamesList(String namesList) { this.namesList = namesList; }
    public String getSourceList() { return sourceList; }
    public void setSourceList(String sourceList) { this.sourceList = sourceList; }
    public String getVerifyHash() { return verifyHash; }
    public void setVerifyHash(String verifyHash) { this.verifyHash = verifyHash; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
}