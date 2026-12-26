package com.krikbuzz.backend.service;

import com.krikbuzz.backend.config.PushProperties;
import com.krikbuzz.backend.dto.PushSubscriptionRequest;
import com.krikbuzz.backend.dto.PushPreferencesRequest;
import com.krikbuzz.backend.entity.PushSubscription;
import com.krikbuzz.backend.repository.PushSubscriptionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.Map;

@Service
public class PushSubscriptionService {

    private final PushSubscriptionRepository repository;
    private final PushEndpointValidator endpointValidator;
    private final PushProperties properties;

    public PushSubscriptionService(
            PushSubscriptionRepository repository,
            PushEndpointValidator endpointValidator,
            PushProperties properties) {

        this.repository = repository;
        this.endpointValidator = endpointValidator;
        this.properties = properties;
    }

    @Transactional
    public Map<String, Object> subscribe(
            Long userId,
            PushSubscriptionRequest request) {

        if (!properties.isConfigured()) {
            throw new IllegalStateException(
                    "Push notifications are unavailable."
            );
        }

        if (!endpointValidator.isAllowed(request.endpoint())) {
            throw new IllegalArgumentException(
                    "Invalid push notification endpoint."
            );
        }

        validateKeys(request.p256dh(), request.auth());

        PushSubscription subscription =
                repository.findByEndpoint(request.endpoint())
                        .orElseGet(PushSubscription::new);

        if (subscription.getUserId() != null
                && !subscription.getUserId().equals(userId)) {

            throw new IllegalStateException(
                    "Subscription belongs to another account."
            );
        }

        subscription.setUserId(userId);
        subscription.setEndpoint(request.endpoint());
        subscription.setP256dh(request.p256dh());
        subscription.setAuth(request.auth());

        subscription.setWicketEnabled(
                request.wicketEnabled()
        );

        subscription.setSixEnabled(
                request.sixEnabled()
        );

        subscription.setResultEnabled(
                request.resultEnabled()
        );

        subscription.setActive(true);

        repository.save(subscription);

        return createResponse(subscription);
    }

    @Transactional
    public Map<String, Object> updatePreferences(
            Long userId,
            PushPreferencesRequest request) {

        PushSubscription subscription =
                repository.findByUserIdAndEndpoint(
                        userId,
                        request.endpoint()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Subscription not found."
                        )
                );

        subscription.setWicketEnabled(
                request.wicketEnabled()
        );

        subscription.setSixEnabled(
                request.sixEnabled()
        );

        subscription.setResultEnabled(
                request.resultEnabled()
        );

        repository.save(subscription);

        return createResponse(subscription);
    }

    @Transactional
    public void unsubscribe(
            Long userId,
            String endpoint) {

        repository.deleteByUserIdAndEndpoint(
                userId,
                endpoint
        );
    }

    private void validateKeys(
            String p256dh,
            String auth) {

        try {
            byte[] publicKey =
                    Base64.getUrlDecoder().decode(p256dh);

            byte[] authKey =
                    Base64.getUrlDecoder().decode(auth);

            if (publicKey.length != 65
                    || publicKey[0] != 4
                    || authKey.length != 16) {

                throw new IllegalArgumentException(
                        "Invalid subscription keys."
                );
            }

        } catch (IllegalArgumentException exception) {

            throw new IllegalArgumentException(
                    "Invalid subscription encryption keys."
            );
        }
    }

    private Map<String, Object> createResponse(
            PushSubscription subscription) {

        return Map.of(
                "id", subscription.getId(),
                "active", subscription.isActive(),
                "wicketEnabled",
                subscription.isWicketEnabled(),
                "sixEnabled",
                subscription.isSixEnabled(),
                "resultEnabled",
                subscription.isResultEnabled()
        );
    }
}