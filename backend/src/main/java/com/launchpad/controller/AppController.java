package com.launchpad.controller;

import com.launchpad.dto.AppDTO;
import com.launchpad.dto.AppFilterRequest;
import com.launchpad.service.AppService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/apps")
public class AppController {

    private final AppService appService;

    public AppController(AppService appService) {
        this.appService = appService;
    }

    @GetMapping
    public Page<AppDTO> getApps(AppFilterRequest filter) {
        return appService.getApps(filter);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppDTO> getApp(@PathVariable Long id) {
        return appService.getAppById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/today")
    public List<AppDTO> getTodayApps() {
        return appService.getTodayApps();
    }
}
