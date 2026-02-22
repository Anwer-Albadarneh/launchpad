package com.launchpad.service;

import com.launchpad.dto.TrendDTO;
import com.launchpad.repository.AppRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class TrendService {

    private final AppRepository appRepository;

    public TrendService(AppRepository appRepository) {
        this.appRepository = appRepository;
    }

    public TrendDTO getDailyTrends(int days) {
        LocalDate since = LocalDate.now().minusDays(days);
        return TrendDTO.fromPairs(appRepository.countByLaunchDateSince(since));
    }

    public TrendDTO getCategoryBreakdown() {
        return TrendDTO.fromPairs(appRepository.countByCategory());
    }

    public TrendDTO getSourceBreakdown() {
        return TrendDTO.fromPairs(appRepository.countBySource());
    }
}
