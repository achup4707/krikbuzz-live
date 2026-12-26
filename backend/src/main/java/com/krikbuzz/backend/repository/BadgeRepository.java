
package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.Badge;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BadgeRepository
        extends JpaRepository<Badge, String> {

    List<Badge> findAllByOrderByDisplayOrderAsc();

    List<Badge> findByCategoryOrderByDisplayOrderAsc(
            String category
    );

    List<Badge> findByRarityOrderByDisplayOrderAsc(
            String rarity
    );

    Optional<Badge> findByName(String name);
}
