package com.launchpad.service;

import com.launchpad.dto.RatingRequest;
import com.launchpad.model.App;
import com.launchpad.model.Rating;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.RatingRepository;
import org.springframework.stereotype.Service;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final AppRepository appRepository;

    public RatingService(RatingRepository ratingRepository, AppRepository appRepository) {
        this.ratingRepository = ratingRepository;
        this.appRepository = appRepository;
    }

    public Rating rateApp(Long appId, RatingRequest request) {
        App app = appRepository.findById(appId)
            .orElseThrow(() -> new IllegalArgumentException("App not found: " + appId));

        Rating rating = new Rating();
        rating.setApp(app);
        rating.setScore(request.getScore());
        rating.setNotes(request.getNotes());
        return ratingRepository.save(rating);
    }
}
