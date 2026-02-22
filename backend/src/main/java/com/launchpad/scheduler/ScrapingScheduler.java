package com.launchpad.scheduler;

import com.launchpad.service.scraper.ScraperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ScrapingScheduler {

    private static final Logger log = LoggerFactory.getLogger(ScrapingScheduler.class);

    private final List<ScraperService> scrapers;

    @Value("${app.scraper.enabled:true}")
    private boolean scraperEnabled;

    private LocalDateTime lastRunTime;
    private String lastRunResult;

    public ScrapingScheduler(List<ScraperService> scrapers) {
        this.scrapers = scrapers;
    }

    // Run daily at 08:00 UTC
    @Scheduled(cron = "0 0 8 * * *", zone = "UTC")
    public void scheduledScrape() {
        if (!scraperEnabled) {
            log.info("Scraper is disabled. Skipping scheduled run.");
            return;
        }
        runAllScrapers();
    }

    public String runAllScrapers() {
        log.info("=== Starting scrape run at {} ===", LocalDateTime.now());
        lastRunTime = LocalDateTime.now();
        StringBuilder result = new StringBuilder();
        int totalSaved = 0;

        for (ScraperService scraper : scrapers) {
            try {
                log.info("Running scraper: {}", scraper.getSourceName());
                int saved = scraper.scrape();
                totalSaved += saved;
                result.append(String.format("%s: %d new apps. ", scraper.getSourceName(), saved));
            } catch (Exception e) {
                log.error("Scraper {} failed: {}", scraper.getSourceName(), e.getMessage());
                result.append(String.format("%s: FAILED (%s). ", scraper.getSourceName(), e.getMessage()));
            }
        }

        lastRunResult = String.format("Total: %d new apps. %s", totalSaved, result);
        log.info("=== Scrape run complete. {} ===", lastRunResult);
        return lastRunResult;
    }

    public LocalDateTime getLastRunTime() {
        return lastRunTime;
    }

    public String getLastRunResult() {
        return lastRunResult;
    }
}
