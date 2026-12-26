package com.krikbuzz.backend.repository;

import com.krikbuzz.backend.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PushSubscriptionRepository
        extends JpaRepository<PushSubscription, Long> {

    Optional<PushSubscription> findByEndpoint(
            String endpoint
    );

    List<PushSubscription> findByUserId(
            Long userId
    );

    Optional<PushSubscription> findByUserIdAndEndpoint(
            Long userId,
            String endpoint
    );

    List<PushSubscription> findByActiveTrue();

    List<PushSubscription>
    findByActiveTrueAndWicketEnabledTrue();

    List<PushSubscription>
    findByActiveTrueAndSixEnabledTrue();

    List<PushSubscription>
    findByActiveTrueAndResultEnabledTrue();

    void deleteByUserIdAndEndpoint(
            Long userId,
            String endpoint
    );
}