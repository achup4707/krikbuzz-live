package com.krikbuzz.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PushProperties {

    @Value("${push.enabled:false}")
    private boolean enabled;

    @Value("${push.vapid.public-key:}")
    private String publicKey;

    @Value("${push.vapid.private-key:}")
    private String privateKey;

    @Value("${push.vapid.subject:}")
    private String subject;

    @Value("${push.ttl-seconds:60}")
    private int ttlSeconds;

    public boolean isEnabled() {
        return enabled;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public String getSubject() {
        return subject;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    public boolean isConfigured() {
        return enabled
                && publicKey != null
                && !publicKey.isBlank()
                && privateKey != null
                && !privateKey.isBlank()
                && subject != null
                && !subject.isBlank();
    }
}