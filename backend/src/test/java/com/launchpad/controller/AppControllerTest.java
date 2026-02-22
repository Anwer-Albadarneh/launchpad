package com.launchpad.controller;

import com.launchpad.dto.AppDTO;
import com.launchpad.dto.AppFilterRequest;
import com.launchpad.service.AppService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppControllerTest {

    @Mock
    private AppService appService;

    @InjectMocks
    private AppController appController;

    private AppDTO createTestDTO() {
        AppDTO dto = new AppDTO();
        dto.setId(1L);
        dto.setName("Test App");
        dto.setDescription("A test application");
        dto.setUrl("https://testapp.com");
        dto.setSourceName("hackernews");
        dto.setCategoryName("AI");
        dto.setLaunchDate(LocalDate.of(2026, 1, 15));
        dto.setUpvotesFromSource(42);
        dto.setAverageRating(4.0);
        return dto;
    }

    @Test
    void getApps_returnsPagedResults() {
        AppDTO dto = createTestDTO();
        Page<AppDTO> page = new PageImpl<>(List.of(dto));
        when(appService.getApps(any())).thenReturn(page);

        Page<AppDTO> result = appController.getApps(new AppFilterRequest());

        assertEquals(1, result.getTotalElements());
        assertEquals("Test App", result.getContent().get(0).getName());
    }

    @Test
    void getApp_found() {
        when(appService.getAppById(1L)).thenReturn(Optional.of(createTestDTO()));

        ResponseEntity<AppDTO> result = appController.getApp(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("Test App", result.getBody().getName());
    }

    @Test
    void getApp_notFound() {
        when(appService.getAppById(99L)).thenReturn(Optional.empty());

        ResponseEntity<AppDTO> result = appController.getApp(99L);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void getTodayApps_returnsList() {
        when(appService.getTodayApps()).thenReturn(List.of(createTestDTO()));

        List<AppDTO> result = appController.getTodayApps();

        assertEquals(1, result.size());
        assertEquals("Test App", result.get(0).getName());
    }
}
