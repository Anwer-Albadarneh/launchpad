package com.launchpad.service;

import com.launchpad.dto.AppDTO;
import com.launchpad.dto.AppFilterRequest;
import com.launchpad.model.App;
import com.launchpad.repository.AppRepository;
import com.launchpad.repository.RatingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AppService {

    private final AppRepository appRepository;
    private final RatingRepository ratingRepository;

    public AppService(AppRepository appRepository, RatingRepository ratingRepository) {
        this.appRepository = appRepository;
        this.ratingRepository = ratingRepository;
    }

    public Page<AppDTO> getApps(AppFilterRequest filter) {
        Sort sort = Sort.by(
            "asc".equalsIgnoreCase(filter.getDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC,
            filter.getSort()
        );
        PageRequest pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        Page<App> apps = appRepository.findFiltered(
            filter.getSearch(),
            filter.getCategoryId(),
            filter.getSourceId(),
            filter.getDateFrom(),
            filter.getDateTo(),
            pageable
        );

        return apps.map(app -> {
            Double avgRating = ratingRepository.averageScoreByAppId(app.getId()).orElse(null);
            return AppDTO.fromEntity(app, avgRating);
        });
    }

    public Optional<AppDTO> getAppById(Long id) {
        return appRepository.findById(id).map(app -> {
            Double avgRating = ratingRepository.averageScoreByAppId(app.getId()).orElse(null);
            return AppDTO.fromEntity(app, avgRating);
        });
    }

    public List<AppDTO> getTodayApps() {
        return appRepository.findByLaunchDate(LocalDate.now()).stream()
            .map(app -> {
                Double avgRating = ratingRepository.averageScoreByAppId(app.getId()).orElse(null);
                return AppDTO.fromEntity(app, avgRating);
            })
            .toList();
    }
}
