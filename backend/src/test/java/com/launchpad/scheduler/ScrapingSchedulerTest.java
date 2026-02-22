package com.launchpad.scheduler;

import com.launchpad.service.scraper.ScraperService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScrapingSchedulerTest {

    @Test
    void runAllScrapers_aggregatesResults() {
        ScraperService scraper1 = mock(ScraperService.class);
        when(scraper1.getSourceName()).thenReturn("source1");
        when(scraper1.scrape()).thenReturn(5);

        ScraperService scraper2 = mock(ScraperService.class);
        when(scraper2.getSourceName()).thenReturn("source2");
        when(scraper2.scrape()).thenReturn(3);

        ScrapingScheduler scheduler = new ScrapingScheduler(List.of(scraper1, scraper2));

        String result = scheduler.runAllScrapers();

        assertNotNull(result);
        assertTrue(result.contains("8"));
        assertTrue(result.contains("source1: 5"));
        assertTrue(result.contains("source2: 3"));
        assertNotNull(scheduler.getLastRunTime());
    }

    @Test
    void runAllScrapers_handlesFailures() {
        ScraperService scraper1 = mock(ScraperService.class);
        when(scraper1.getSourceName()).thenReturn("failing");
        when(scraper1.scrape()).thenThrow(new RuntimeException("Network error"));

        ScraperService scraper2 = mock(ScraperService.class);
        when(scraper2.getSourceName()).thenReturn("working");
        when(scraper2.scrape()).thenReturn(2);

        ScrapingScheduler scheduler = new ScrapingScheduler(List.of(scraper1, scraper2));

        String result = scheduler.runAllScrapers();

        assertTrue(result.contains("FAILED"));
        assertTrue(result.contains("working: 2"));
    }
}
