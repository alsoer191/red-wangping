package com.wangping.red_wangping.dto;

/**
 * Body for POST /api/routes/plan.
 */
public class RoutePlanRequest {
    private String duration;
    private String audience;
    private String theme;
    private String energy;
    private Boolean accessible;
    private String groupSize;
    private String userKey;

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getEnergy() { return energy; }
    public void setEnergy(String energy) { this.energy = energy; }
    public Boolean getAccessible() { return accessible; }
    public void setAccessible(Boolean accessible) { this.accessible = accessible; }
    public String getGroupSize() { return groupSize; }
    public void setGroupSize(String groupSize) { this.groupSize = groupSize; }
    public String getUserKey() { return userKey; }
    public void setUserKey(String userKey) { this.userKey = userKey; }
}