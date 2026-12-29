package com.wangping.red_wangping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exhibition")
public class Exhibition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 255)
    private String subtitle;

    @Column(nullable = false, length = 16)
    private String theme;

    @Column(length = 512)
    private String cover;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String sections;

    @Column(name = "related_story_ids", columnDefinition = "TEXT")
    private String relatedStoryIds;

    @Column(length = 16)
    private String status = "published";

    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }
    public String getSections() { return sections; }
    public void setSections(String sections) { this.sections = sections; }
    public String getRelatedStoryIds() { return relatedStoryIds; }
    public void setRelatedStoryIds(String relatedStoryIds) { this.relatedStoryIds = relatedStoryIds; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }
}