package com.wangping.red_wangping.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "route_stop")
public class RouteStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "route_id", nullable = false)
    private Long routeId;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "landmark_id")
    private Long landmarkId;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "stay_min", nullable = false)
    private Integer stayMin = 20;

    @Column(name = "spirit_keyword", length = 64)
    private String spiritKeyword;

    @Column(name = "learning_goal", columnDefinition = "TEXT")
    private String learningGoal;

    @Column(name = "source_content", columnDefinition = "TEXT")
    private String sourceContent;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String sources;

    @Column(columnDefinition = "TEXT")
    private String question;

    @Column(name = "audio_url", length = 512)
    private String audioUrl;

    @Column(name = "story_ids", columnDefinition = "TEXT")
    private String storyIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Long getLandmarkId() { return landmarkId; }
    public void setLandmarkId(Long landmarkId) { this.landmarkId = landmarkId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getStayMin() { return stayMin; }
    public void setStayMin(Integer stayMin) { this.stayMin = stayMin; }
    public String getSpiritKeyword() { return spiritKeyword; }
    public void setSpiritKeyword(String spiritKeyword) { this.spiritKeyword = spiritKeyword; }
    public String getLearningGoal() { return learningGoal; }
    public void setLearningGoal(String learningGoal) { this.learningGoal = learningGoal; }
    public String getSourceContent() { return sourceContent; }
    public void setSourceContent(String sourceContent) { this.sourceContent = sourceContent; }
    public String getSources() { return sources; }
    public void setSources(String sources) { this.sources = sources; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public String getStoryIds() { return storyIds; }
    public void setStoryIds(String storyIds) { this.storyIds = storyIds; }
}