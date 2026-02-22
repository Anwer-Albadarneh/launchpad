package com.launchpad.service.scraper;

import com.launchpad.model.App;
import com.launchpad.model.Source;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.SourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Service
public class HackerNewsScraperService implements ScraperService {

    private static final Logger log = LoggerFactory.getLogger(HackerNewsScraperService.class);
    private static final String HN_API = "https://hacker-news.firebaseio.com/v0";
    private static final String SOURCE_NAME = "hackernews";
    private static final int MAX_ITEMS = 50;

    private final RestTemplate restTemplate;
    private final AppRepository appRepository;
    private final SourceRepository sourceRepository;
    private final CategoryDetector categoryDetector;

    public HackerNewsScraperService(RestTemplate restTemplate, AppRepository appRepository,
                                     SourceRepository sourceRepository, CategoryDetector categoryDetector) {
        this.restTemplate = restTemplate;
        this.appRepository = appRepository;
        this.sourceRepository = sourceRepository;
        this.categoryDetector = categoryDetector;
    }

    @Override
    public String getSourceName() {
        return SOURCE_NAME;
    }

    @Override
    public int scrape() {
        log.info("Starting Hacker News scrape...");
        Source source = sourceRepository.findByName(SOURCE_NAME).orElse(null);
        if (source == null) {
            log.error("Source '{}' not found in database. Run data.sql first.", SOURCE_NAME);
            return 0;
        }

        int saved = 0;
        try {
            // Fetch top stories and new stories to find "Show HN" posts
            Long[] topStories = restTemplate.getForObject(HN_API + "/topstories.json", Long[].class);
            Long[] newStories = restTemplate.getForObject(HN_API + "/newstories.json", Long[].class);

            if (topStories == null && newStories == null) {
                log.warn("No stories returned from HN API");
                return 0;
            }

            // Combine and deduplicate, limit to MAX_ITEMS from each
            java.util.Set<Long> storyIds = new java.util.LinkedHashSet<>();
            if (topStories != null) {
                for (int i = 0; i < Math.min(topStories.length, MAX_ITEMS); i++) {
                    storyIds.add(topStories[i]);
                }
            }
            if (newStories != null) {
                for (int i = 0; i < Math.min(newStories.length, MAX_ITEMS); i++) {
                    storyIds.add(newStories[i]);
                }
            }

            for (Long storyId : storyIds) {
                try {
                    saved += processStory(storyId, source);
                    Thread.sleep(200); // Rate limiting: 200ms between requests
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.warn("Failed to process HN story {}: {}", storyId, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch HN stories list: {}", e.getMessage());
        }

        log.info("Hacker News scrape complete. Saved {} new apps.", saved);
        return saved;
    }

    @SuppressWarnings("unchecked")
    private int processStory(Long storyId, Source source) {
        Map<String, Object> story = restTemplate.getForObject(
            HN_API + "/item/" + storyId + ".json", Map.class);

        if (story == null || story.get("title") == null) return 0;

        String title = (String) story.get("title");

        // Only keep "Show HN" posts — these are new launches/products
        if (!title.startsWith("Show HN:") && !title.startsWith("Show HN –")) {
            return 0;
        }

        String externalId = String.valueOf(storyId);

        // Deduplication check
        if (appRepository.findBySourceIdAndExternalId(source.getId(), externalId).isPresent()) {
            return 0;
        }

        // Clean the title: remove "Show HN:" prefix
        String cleanTitle = title.replaceFirst("^Show HN[:\\s–-]+\\s*", "").trim();
        String url = (String) story.get("url");
        String text = (String) story.get("text"); // self-post text as description
        int score = story.get("score") != null ? ((Number) story.get("score")).intValue() : 0;

        // Determine launch date from timestamp
        long time = story.get("time") != null ? ((Number) story.get("time")).longValue() : 0;
        LocalDate launchDate = time > 0
            ? Instant.ofEpochSecond(time).atZone(ZoneId.of("UTC")).toLocalDate()
            : LocalDate.now();

        // Build description from text or title
        String description = text != null && !text.isEmpty() ? text : cleanTitle;

        // If no external URL, link to HN item
        if (url == null || url.isEmpty()) {
            url = "https://news.ycombinator.com/item?id=" + storyId;
        }

        App app = new App();
        app.setName(cleanTitle);
        app.setDescription(description);
        app.setUrl(url);
        app.setSource(source);
        app.setCategory(categoryDetector.detect(cleanTitle, description));
        app.setExternalId(externalId);
        app.setLaunchDate(launchDate);
        app.setScrapedAt(LocalDateTime.now());
        app.setUpvotesFromSource(score);

        appRepository.save(app);
        log.debug("Saved HN app: {}", cleanTitle);
        return 1;
    }
}
