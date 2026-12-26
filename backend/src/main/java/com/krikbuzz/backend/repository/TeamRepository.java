package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeamRepository
        extends JpaRepository<Team, String> {

    Optional<Team> findByName(String name);

    Optional<Team> findByShortName(String shortName);

    boolean existsByShortName(String shortName);
}