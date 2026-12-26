package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.SeriesAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeriesAnalysisRepository
        extends JpaRepository<SeriesAnalysis, Long> {

    List<SeriesAnalysis> findBySeriesIdOrderByCompletedMatchesDesc(
            String seriesId
    );

    Optional<SeriesAnalysis> findFirstBySeriesIdOrderByCompletedMatchesDesc(
            String seriesId
    );

    @Query("""
            SELECT s FROM SeriesAnalysis s
            WHERE s.seriesId = :seriesId
            AND s.completedMatches = :completedMatches
            """)
    Optional<SeriesAnalysis> findBySeriesIdAndCompletedMatches(
            @Param("seriesId") String seriesId,
            @Param("completedMatches") int completedMatches
    );

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0
            THEN true ELSE false END
            FROM SeriesAnalysis s
            WHERE s.seriesId = :seriesId
            AND s.completedMatches = :completedMatches
            """)
    boolean existsBySeriesIdAndCompletedMatches(
            @Param("seriesId") String seriesId,
            @Param("completedMatches") int completedMatches
    );
}