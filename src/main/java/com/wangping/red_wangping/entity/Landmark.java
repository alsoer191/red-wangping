package com.wangping.red_wangping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "landmark")
public class Landmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "position_json", length = 255)
    private String positionJson;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 32)
    private String category = "site";

    @Column(name = "story_ids", columnDefinition = "TEXT")
    private String storyIds;

    @Column(name = "route_ids", columnDefinition = "TEXT")
    private String routeIds;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPositionJson() { return positionJson; }
    public void setPositionJson(String positionJson) { this.positionJson = positionJson; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStoryIds() { return storyIds; }
    public void setStoryIds(String storyIds) { this.storyIds = storyIds; }
    public String getRouteIds() { return routeIds; }
    public void setRouteIds(String routeIds) { this.routeIds = routeIds; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}