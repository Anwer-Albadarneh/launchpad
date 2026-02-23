package com.launchpad.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "apps", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"source_id", "external_id"})
}, indexes = {
    @Index(name = "idx_apps_launch_date", columnList = "launchDate DESC"),
    @Index(name = "idx_apps_category", columnList = "category_id"),
    @Index(name = "idx_apps_source", columnList = "source_id")
})
public class App {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String url;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_id")
    private Source source;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "external_id", length = 255)
    private String externalId;

    @Column(name = "launch_date", nullable = false)
    private LocalDate launchDate;

    @Column(name = "scraped_at")
    private LocalDateTime scrapedAt = LocalDateTime.now();

    @Column(name = "upvotes_from_source")
    private int upvotesFromSource = 0;

    public App() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Source getSource() { return source; }
    public void setSource(Source source) { this.source = source; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public LocalDate getLaunchDate() { return launchDate; }
    public void setLaunchDate(LocalDate launchDate) { this.launchDate = launchDate; }

    public LocalDateTime getScrapedAt() { return scrapedAt; }
    public void setScrapedAt(LocalDateTime scrapedAt) { this.scrapedAt = scrapedAt; }

    public int getUpvotesFromSource() { return upvotesFromSource; }
    public void setUpvotesFromSource(int upvotesFromSource) { this.upvotesFromSource = upvotesFromSource; }
}
