package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Series;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeriesRepository
        extends JpaRepository<Series, String> {

    List<Series> findByStatus(String status);

    List<Series> findAllByOrderByStartDateDesc();

    List<Series> findByStatusOrderByStartDateAsc(
            String status);

    List<Series> findByTeam1_IdOrTeam2_Id(
            String team1Id, String team2Id);

    List<Series> findByNameContainingIgnoreCase(
            String name);
}