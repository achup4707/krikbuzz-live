package com.krikbuzz.backend.service;

import com.krikbuzz.backend.config.PushProperties;
import com.krikbuzz.backend.entity.PushSubscription;
import com.krikbuzz.backend.dto.MatchNotificationEvent;

import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

import java.security.Security;
import java.nio.charset.StandardCharsets;

@Service
public class WebPushDeliveryService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    WebPushDeliveryService.class
            );

    private final PushProperties properties;
    private final PushEndpointValidator endpointValidator;
    private final ObjectMapper objectMapper;

    private PushService pushService;

    public WebPushDeliveryService(
            PushProperties properties,
            PushEndpointValidator endpointValidator,
            ObjectMapper objectMapper) {

        this.properties = properties;
        this.endpointValidator = endpointValidator;
        this.objectMapper = objectMapper;
    }

    private synchronized PushService getPushService()
            throws Exception {

        if (pushService == null) {

            if (Security.getProvider("BC") == null) {
                Security.addProvider(
                        new BouncyCastleProvider()
                );
            }

            pushService = new PushService(
                    properties.getPublicKey(),
                    properties.getPrivateKey(),
                    properties.getSubject()
            );
        }

        return pushService;
    }

    public int sendNotification(
            PushSubscription subscription,
            MatchNotificationEvent event) {

        if (!properties.isConfigured()
                || !subscription.isActive()) {
            return -1;
        }

        if (!endpointValidator.isAllowed(
                subscription.getEndpoint())) {
            return -1;
        }

        try {
            String payload =
                    objectMapper.writeValueAsString(event);

            Notification notification =
                    new Notification(
                            subscription.getEndpoint(),
                            subscription.getP256dh(),
                            subscription.getAuth(),
                            payload.getBytes(
                                    StandardCharsets.UTF_8
                            ),
                            properties.getTtlSeconds()
                    );

            int status = getPushService()
                    .send(notification)
                    .getStatusLine()
                    .getStatusCode();

            log.debug(
                    "Push delivery status: {}",
                    status
            );

            return status;

        } catch (Exception exception) {

            log.warn(
                    "Push delivery failed for subscription {}",
                    subscription.getId()
            );

            return -1;
        }
    }
}