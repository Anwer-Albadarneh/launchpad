package com.launchpad.controller;

import com.launchpad.scheduler.ScrapingScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/scraper")
public class ScraperController {

    private final ScrapingScheduler scrapingScheduler;

    public ScraperController(ScrapingScheduler scrapingScheduler) {
        this.scrapingScheduler = scrapingScheduler;
    }

    @PostMapping("/run")
    public ResponseEntity<Map<String, String>> triggerScrape() {
        String result = scrapingScheduler.runAllScrapers();
        return ResponseEntity.ok(Map.of("result", result));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
            "lastRunTime", scrapingScheduler.getLastRunTime() != null
                ? scrapingScheduler.getLastRunTime().toString() : "never",
            "lastRunResult", scrapingScheduler.getLastRunResult() != null
                ? scrapingScheduler.getLastRunResult() : "No scrape has run yet"
        ));
    }
}
