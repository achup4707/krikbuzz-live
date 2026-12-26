package com.krikbuzz.backend.service;

import com.krikbuzz.backend.config.PushProperties;
import com.krikbuzz.backend.dto.MatchNotificationEvent;
import com.krikbuzz.backend.entity.PushSubscription;
import com.krikbuzz.backend.repository.PushSubscriptionRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Service
public class PushNotificationAutomationService {

    private final PushSubscriptionRepository repository;
    private final WebPushDeliveryService deliveryService;
    private final PushProperties properties;

    public PushNotificationAutomationService(
            PushSubscriptionRepository repository,
            WebPushDeliveryService deliveryService,
            PushProperties properties) {

        this.repository = repository;
        this.deliveryService = deliveryService;
        this.properties = properties;
    }

    @Async("pushTaskExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleNotification(
            MatchNotificationEvent event) {

        if (!properties.isConfigured()) {
            return;
        }

        List<PushSubscription> subscriptions =
                switch (event.eventType()) {

                    case "WICKET" ->
                            repository
                                    .findByActiveTrueAndWicketEnabledTrue();

                    case "SIX" ->
                            repository
                                    .findByActiveTrueAndSixEnabledTrue();

                    case "MATCH_RESULT" ->
                            repository
                                    .findByActiveTrueAndResultEnabledTrue();

                    default -> List.of();
                };

        for (PushSubscription subscription : subscriptions) {

            int status = deliveryService.sendNotification(
                    subscription,
                    event
            );

            // Remove expired browser subscriptions

            if (status == 404 || status == 410) {

                repository.deleteById(
                        subscription.getId()
                );
            }
        }
    }
}