package com.launchpad.service;

import com.launchpad.dto.AppDTO;
import com.launchpad.dto.AppFilterRequest;
import com.launchpad.model.App;
import com.launchpad.model.Category;
import com.launchpad.model.Source;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppServiceTest {

    @Mock
    private AppRepository appRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private AppService appService;

    private App testApp;

    @BeforeEach
    void setUp() {
        Source source = new Source("hackernews", "https://news.ycombinator.com");
        source.setId(1L);

        Category category = new Category("AI", "ai");
        category.setId(1L);

        testApp = new App();
        testApp.setId(1L);
        testApp.setName("Test App");
        testApp.setDescription("A test application");
        testApp.setUrl("https://testapp.com");
        testApp.setSource(source);
        testApp.setCategory(category);
        testApp.setLaunchDate(LocalDate.now());
        testApp.setExternalId("123");
    }

    @Test
    void getApps_returnsPagedResults() {
        AppFilterRequest filter = new AppFilterRequest();
        Page<App> page = new PageImpl<>(List.of(testApp), PageRequest.of(0, 20), 1);

        when(appRepository.findFiltered(any(), any(), any(), any(), any(), any())).thenReturn(page);
        when(ratingRepository.averageScoreByAppId(1L)).thenReturn(Optional.of(4.5));

        Page<AppDTO> result = appService.getApps(filter);

        assertEquals(1, result.getTotalElements());
        assertEquals("Test App", result.getContent().get(0).getName());
        assertEquals(4.5, result.getContent().get(0).getAverageRating());
    }

    @Test
    void getAppById_found() {
        when(appRepository.findById(1L)).thenReturn(Optional.of(testApp));
        when(ratingRepository.averageScoreByAppId(1L)).thenReturn(Optional.empty());

        Optional<AppDTO> result = appService.getAppById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test App", result.get().getName());
        assertNull(result.get().getAverageRating());
    }

    @Test
    void getAppById_notFound() {
        when(appRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<AppDTO> result = appService.getAppById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void getTodayApps_returnsCurrentDayApps() {
        when(appRepository.findByLaunchDate(LocalDate.now())).thenReturn(List.of(testApp));
        when(ratingRepository.averageScoreByAppId(1L)).thenReturn(Optional.of(3.0));

        List<AppDTO> result = appService.getTodayApps();

        assertEquals(1, result.size());
        assertEquals("hackernews", result.get(0).getSourceName());
    }
}
