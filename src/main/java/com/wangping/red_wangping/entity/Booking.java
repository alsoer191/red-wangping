package com.wangping.red_wangping.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_name", length = 255)
    private String teamName;

    @Column(name = "real_name", length = 64)
    private String realName;

    @Column(length = 128)
    private String contact;

    @Column(name = "book_date")
    private LocalDate bookDate;

    @Column(name = "group_size", length = 32)
    private String groupSize;

    @Column(name = "route_code", length = 32)
    private String routeCode;

    @Column(name = "route_title", length = 255)
    private String routeTitle;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(length = 16)
    private String status = "pending";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public LocalDate getBookDate() { return bookDate; }
    public void setBookDate(LocalDate bookDate) { this.bookDate = bookDate; }
    public String getGroupSize() { return groupSize; }
    public void setGroupSize(String groupSize) { this.groupSize = groupSize; }
    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }
    public String getRouteTitle() { return routeTitle; }
    public void setRouteTitle(String routeTitle) { this.routeTitle = routeTitle; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}