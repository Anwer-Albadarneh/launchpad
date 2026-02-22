package com.launchpad.controller;

import com.launchpad.dto.TrendDTO;
import com.launchpad.service.TrendService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trends")
public class TrendController {

    private final TrendService trendService;

    public TrendController(TrendService trendService) {
        this.trendService = trendService;
    }

    @GetMapping("/daily")
    public TrendDTO getDailyTrends(@RequestParam(defaultValue = "30") int days) {
        return trendService.getDailyTrends(days);
    }

    @GetMapping("/categories")
    public TrendDTO getCategoryBreakdown() {
        return trendService.getCategoryBreakdown();
    }

    @GetMapping("/sources")
    public TrendDTO getSourceBreakdown() {
        return trendService.getSourceBreakdown();
    }
}
