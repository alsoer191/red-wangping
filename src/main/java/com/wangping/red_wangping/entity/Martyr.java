package com.wangping.red_wangping.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "martyr")
public class Martyr {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(length = 16)
    private String gender = "unknown";

    @Column(name = "birth_year")
    private Integer birthYear;

    @Column(name = "death_year")
    private Integer deathYear;

    @Column(name = "native_place", length = 255)
    private String nativePlace;

    @Column(length = 255)
    private String unit;

    @Column(name = "rank_title", length = 128)
    private String rankTitle;

    @Column(name = "cemetery_area", length = 255)
    private String cemeteryArea;

    @Column(columnDefinition = "TEXT")
    private String epitaph;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 512)
    private String photo;

    @Column(name = "is_unknown", nullable = false)
    private Boolean isUnknown = false;

    // JSON text
    @Column(columnDefinition = "TEXT")
    private String sources;

    @Column(length = 16)
    private String authorization = "pending";

    @Column(length = 16)
    private String status = "draft";

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Integer getBirthYear() { return birthYear; }
    public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }
    public Integer getDeathYear() { return deathYear; }
    public void setDeathYear(Integer deathYear) { this.deathYear = deathYear; }
    public String getNativePlace() { return nativePlace; }
    public void setNativePlace(String nativePlace) { this.nativePlace = nativePlace; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRankTitle() { return rankTitle; }
    public void setRankTitle(String rankTitle) { this.rankTitle = rankTitle; }
    public String getCemeteryArea() { return cemeteryArea; }
    public void setCemeteryArea(String cemeteryArea) { this.cemeteryArea = cemeteryArea; }
    public String getEpitaph() { return epitaph; }
    public void setEpitaph(String epitaph) { this.epitaph = epitaph; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public Boolean getIsUnknown() { return isUnknown; }
    public void setIsUnknown(Boolean isUnknown) { this.isUnknown = isUnknown; }
    public String getSources() { return sources; }
    public void setSources(String sources) { this.sources = sources; }
    public String getAuthorization() { return authorization; }
    public void setAuthorization(String authorization) { this.authorization = authorization; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}