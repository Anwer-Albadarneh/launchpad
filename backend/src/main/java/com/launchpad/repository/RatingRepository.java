package com.launchpad.repository;

import com.launchpad.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByAppId(Long appId);

    Optional<Rating> findFirstByAppIdOrderByRatedAtDesc(Long appId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.app.id = :appId")
    Optional<Double> averageScoreByAppId(@Param("appId") Long appId);
}
