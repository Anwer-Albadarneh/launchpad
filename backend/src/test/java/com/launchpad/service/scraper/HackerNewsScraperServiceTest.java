package com.launchpad.service.scraper;

import com.launchpad.model.Category;
import com.launchpad.model.Source;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.SourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HackerNewsScraperServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private AppRepository appRepository;

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private CategoryDetector categoryDetector;

    @InjectMocks
    private HackerNewsScraperService scraperService;

    private Source source;

    @BeforeEach
    void setUp() {
        source = new Source("hackernews", "https://news.ycombinator.com");
        source.setId(1L);
    }

    @Test
    void getSourceName_returnsHackernews() {
        assertEquals("hackernews", scraperService.getSourceName());
    }

    @Test
    void scrape_returnsZeroWhenSourceNotFound() {
        when(sourceRepository.findByName("hackernews")).thenReturn(Optional.empty());

        int result = scraperService.scrape();

        assertEquals(0, result);
        verify(restTemplate, never()).getForObject(anyString(), any());
    }

    @Test
    void scrape_savesShowHnPosts() {
        when(sourceRepository.findByName("hackernews")).thenReturn(Optional.of(source));

        // Return one story ID
        when(restTemplate.getForObject(contains("topstories"), eq(Long[].class)))
            .thenReturn(new Long[]{12345L});
        when(restTemplate.getForObject(contains("newstories"), eq(Long[].class)))
            .thenReturn(new Long[]{});

        // Return a "Show HN" story
        Map<String, Object> story = Map.of(
            "title", "Show HN: My Cool App – Build things faster",
            "url", "https://mycoolapp.com",
            "text", "A tool for building things faster",
            "score", 42,
            "time", 1700000000L
        );
        when(restTemplate.getForObject(contains("/item/12345"), eq(Map.class)))
            .thenReturn(story);

        when(appRepository.findBySourceIdAndExternalId(1L, "12345")).thenReturn(Optional.empty());

        Category cat = new Category("Developer Tools", "developer-tools");
        when(categoryDetector.detect(anyString(), anyString())).thenReturn(cat);

        int result = scraperService.scrape();

        assertEquals(1, result);
        verify(appRepository, times(1)).save(argThat(app ->
            app.getName().contains("My Cool App") &&
            app.getUpvotesFromSource() == 42
        ));
    }

    @Test
    void scrape_skipsNonShowHnPosts() {
        when(sourceRepository.findByName("hackernews")).thenReturn(Optional.of(source));

        when(restTemplate.getForObject(contains("topstories"), eq(Long[].class)))
            .thenReturn(new Long[]{99999L});
        when(restTemplate.getForObject(contains("newstories"), eq(Long[].class)))
            .thenReturn(new Long[]{});

        // Regular post, not "Show HN"
        Map<String, Object> story = Map.of(
            "title", "Some Regular News Article",
            "url", "https://example.com",
            "score", 10,
            "time", 1700000000L
        );
        when(restTemplate.getForObject(contains("/item/99999"), eq(Map.class)))
            .thenReturn(story);

        int result = scraperService.scrape();

        assertEquals(0, result);
        verify(appRepository, never()).save(any());
    }

    @Test
    void scrape_skipsDuplicates() {
        when(sourceRepository.findByName("hackernews")).thenReturn(Optional.of(source));

        when(restTemplate.getForObject(contains("topstories"), eq(Long[].class)))
            .thenReturn(new Long[]{11111L});
        when(restTemplate.getForObject(contains("newstories"), eq(Long[].class)))
            .thenReturn(new Long[]{});

        Map<String, Object> story = Map.of(
            "title", "Show HN: Duplicate App",
            "url", "https://dup.com",
            "score", 5,
            "time", 1700000000L
        );
        when(restTemplate.getForObject(contains("/item/11111"), eq(Map.class)))
            .thenReturn(story);

        // Already exists in DB
        when(appRepository.findBySourceIdAndExternalId(1L, "11111"))
            .thenReturn(Optional.of(new com.launchpad.model.App()));

        int result = scraperService.scrape();

        assertEquals(0, result);
        verify(appRepository, never()).save(any());
    }
}
