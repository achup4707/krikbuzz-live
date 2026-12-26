package com.krikbuzz.backend.service;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Locale;

@Service
public class PushEndpointValidator {

    public boolean isAllowed(String endpoint) {

        if (endpoint == null || endpoint.length() > 2048) {
            return false;
        }

        try {
            URI uri = URI.create(endpoint);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getUserInfo() != null
                    || uri.getFragment() != null
                    || (uri.getPort() != -1
                    && uri.getPort() != 443)) {
                return false;
            }

            String host = uri.getHost()
                    .toLowerCase(Locale.ROOT);

            return host.equals("fcm.googleapis.com")
                    || host.equals("updates.push.services.mozilla.com")
                    || host.equals("web.push.apple.com")
                    || host.endsWith(".push.apple.com")
                    || host.endsWith(".notify.windows.com");

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}