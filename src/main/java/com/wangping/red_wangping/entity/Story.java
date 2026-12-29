package com.wangping.red_wangping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "story")
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String type;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1024)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "cover_image", length = 512)
    private String coverImage;

    @Column(name = "audio_url", length = 512)
    private String audioUrl;

    @Column(name = "audio_transcript", columnDefinition = "TEXT")
    private String audioTranscript;

    @Column(name = "read_minutes", nullable = false)
    private Integer readMinutes = 3;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String images;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String sources;

    @Column(name = "related_route_ids", columnDefinition = "TEXT")
    private String relatedRouteIds;

    @Column(name = "related_martyr_ids", columnDefinition = "TEXT")
    private String relatedMartyrIds;

    @Column(length = 16)
    private String authorization = "pending";

    @Column(length = 16)
    private String status = "draft";

    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public String getAudioTranscript() { return audioTranscript; }
    public void setAudioTranscript(String audioTranscript) { this.audioTranscript = audioTranscript; }
    public Integer getReadMinutes() { return readMinutes; }
    public void setReadMinutes(Integer readMinutes) { this.readMinutes = readMinutes; }
    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
    public String getSources() { return sources; }
    public void setSources(String sources) { this.sources = sources; }
    public String getRelatedRouteIds() { return relatedRouteIds; }
    public void setRelatedRouteIds(String relatedRouteIds) { this.relatedRouteIds = relatedRouteIds; }
    public String getRelatedMartyrIds() { return relatedMartyrIds; }
    public void setRelatedMartyrIds(String relatedMartyrIds) { this.relatedMartyrIds = relatedMartyrIds; }
    public String getAuthorization() { return authorization; }
    public void setAuthorization(String authorization) { this.authorization = authorization; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}