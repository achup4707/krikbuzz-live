package com.krikbuzz.backend.service;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class VisitorActivityService {

    private static final long INACTIVITY_TIMEOUT_MS = 120000;

    private final AtomicLong lastActivity =
            new AtomicLong(0);

    public void recordActivity() {
        lastActivity.set(Instant.now().toEpochMilli());
    }

    public boolean hasActiveVisitors() {
        return Instant.now().toEpochMilli()
                - lastActivity.get()
                < INACTIVITY_TIMEOUT_MS;
    }
}