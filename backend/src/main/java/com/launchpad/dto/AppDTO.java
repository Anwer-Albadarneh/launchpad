package com.launchpad.dto;

import com.launchpad.model.App;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AppDTO {

    private Long id;
    private String name;
    private String description;
    private String url;
    private String sourceName;
    private String categoryName;
    private LocalDate launchDate;
    private LocalDateTime scrapedAt;
    private int upvotesFromSource;
    private Double averageRating;

    public AppDTO() {}

    public static AppDTO fromEntity(App app, Double averageRating) {
        AppDTO dto = new AppDTO();
        dto.setId(app.getId());
        dto.setName(app.getName());
        dto.setDescription(app.getDescription());
        dto.setUrl(app.getUrl());
        dto.setSourceName(app.getSource() != null ? app.getSource().getName() : null);
        dto.setCategoryName(app.getCategory() != null ? app.getCategory().getName() : null);
        dto.setLaunchDate(app.getLaunchDate());
        dto.setScrapedAt(app.getScrapedAt());
        dto.setUpvotesFromSource(app.getUpvotesFromSource());
        dto.setAverageRating(averageRating);
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public LocalDate getLaunchDate() { return launchDate; }
    public void setLaunchDate(LocalDate launchDate) { this.launchDate = launchDate; }

    public LocalDateTime getScrapedAt() { return scrapedAt; }
    public void setScrapedAt(LocalDateTime scrapedAt) { this.scrapedAt = scrapedAt; }

    public int getUpvotesFromSource() { return upvotesFromSource; }
    public void setUpvotesFromSource(int upvotesFromSource) { this.upvotesFromSource = upvotesFromSource; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
}
