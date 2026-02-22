package com.launchpad.repository;

import com.launchpad.model.App;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppRepository extends JpaRepository<App, Long> {

    Optional<App> findBySourceIdAndExternalId(Long sourceId, String externalId);

    @Query("""
        SELECT a FROM App a
        LEFT JOIN FETCH a.source
        LEFT JOIN FETCH a.category
        WHERE (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:categoryId IS NULL OR a.category.id = :categoryId)
        AND (:sourceId IS NULL OR a.source.id = :sourceId)
        AND (:dateFrom IS NULL OR a.launchDate >= :dateFrom)
        AND (:dateTo IS NULL OR a.launchDate <= :dateTo)
    """)
    Page<App> findFiltered(
        @Param("search") String search,
        @Param("categoryId") Long categoryId,
        @Param("sourceId") Long sourceId,
        @Param("dateFrom") LocalDate dateFrom,
        @Param("dateTo") LocalDate dateTo,
        Pageable pageable
    );

    List<App> findByLaunchDate(LocalDate date);

    @Query("SELECT a.launchDate, COUNT(a) FROM App a WHERE a.launchDate >= :since GROUP BY a.launchDate ORDER BY a.launchDate")
    List<Object[]> countByLaunchDateSince(@Param("since") LocalDate since);

    @Query("SELECT a.category.name, COUNT(a) FROM App a WHERE a.category IS NOT NULL GROUP BY a.category.name ORDER BY COUNT(a) DESC")
    List<Object[]> countByCategory();

    @Query("SELECT a.source.name, COUNT(a) FROM App a WHERE a.source IS NOT NULL GROUP BY a.source.name ORDER BY COUNT(a) DESC")
    List<Object[]> countBySource();
}
