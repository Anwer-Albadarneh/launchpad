package com.launchpad.controller;

import com.launchpad.dto.RatingRequest;
import com.launchpad.model.Rating;
import com.launchpad.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/apps")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/{id}/rate")
    public ResponseEntity<Void> rateApp(@PathVariable Long id, @Valid @RequestBody RatingRequest request) {
        ratingService.rateApp(id, request);
        return ResponseEntity.ok().build();
    }
}
