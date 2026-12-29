package com.wangping.red_wangping.dto;

import java.util.List;
import java.util.Map;

/**
 * Learning report DTO (used for API responses). namesList / sourceList are
 * delivered as parsed JSON arrays of Maps.
 */
public class LearningReportDto {
    private Long id;
    private String code;
    private String userKey;
    private String routeCode;
    private String routeTitle;
    private Integer stopsVisited;
    private Integer stopsTotal;
    private String displayName;
    private String note;
    private List<Map<?, ?>> namesList;
    private List<Map<?, ?>> sourceList;
    private String verifyHash;
    private String issuedAt;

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
    public List<Map<?, ?>> getNamesList() { return namesList; }
    public void setNamesList(List<Map<?, ?>> namesList) { this.namesList = namesList; }
    public List<Map<?, ?>> getSourceList() { return sourceList; }
    public void setSourceList(List<Map<?, ?>> sourceList) { this.sourceList = sourceList; }
    public String getVerifyHash() { return verifyHash; }
    public void setVerifyHash(String verifyHash) { this.verifyHash = verifyHash; }
    public String getIssuedAt() { return issuedAt; }
    public void setIssuedAt(String issuedAt) { this.issuedAt = issuedAt; }
}