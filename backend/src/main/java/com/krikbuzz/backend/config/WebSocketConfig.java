package com.krikbuzz.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.Arrays;
import java.util.Set;
import java.util.regex.Pattern;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${app.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    private static final Set<String> ALLOWED_MATCH_IDS = Set.of(
            "demo", "demo-2", "demo-3", "demo-4", "demo-5"
    );

    private static final Set<String> ALLOWED_MATCH_TOPICS = Set.of(
            "matches", "chat", "commentary", "scorecard",
            "probability", "analysis", "notifications"
    );

    private static final Set<String> ALLOWED_SERIES_TOPICS = Set.of(
            "series", "series-analysis"
    );

    private static final String ALLOWED_SERIES_ID =
            "ind-aus-t20-2026";

    private static final String UUID_PATTERN =
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-"
                    + "[0-9a-f]{4}-[0-9a-f]{12}";

    private static final Pattern DYNAMIC_MATCH_ID =
            Pattern.compile("demo-" + UUID_PATTERN + "-[1-5]");

    private static final Pattern DYNAMIC_SERIES_ID =
            Pattern.compile("ind-aus-" + UUID_PATTERN);

    // Configure message broker
    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry registry) {

        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    // Register WebSocket endpoint
    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry) {

        String[] origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);

        registry.addEndpoint("/ws")
                .setAllowedOrigins(origins);
    }

    // WebSocket security
    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration) {

        registration.interceptors(new ChannelInterceptor() {

            @Override
            public Message<?> preSend(
                    Message<?> message,
                    MessageChannel channel) {

                StompHeaderAccessor accessor =
                        MessageHeaderAccessor.getAccessor(
                                message,
                                StompHeaderAccessor.class
                        );

                if (accessor == null) {
                    return message;
                }

                StompCommand command = accessor.getCommand();

                // Prevent clients from publishing fake events
                if (StompCommand.SEND.equals(command)) {

                    throw new IllegalArgumentException(
                            "Client publishing is not allowed."
                    );
                }

                // Validate subscription requests
                if (StompCommand.SUBSCRIBE.equals(command)) {

                    String destination = accessor.getDestination();

                    if (!isAllowedDestination(destination)) {

                        throw new IllegalArgumentException(
                                "Subscription destination is not allowed."
                        );
                    }
                }

                return message;
            }
        });
    }

    // Validate subscription destination
    private boolean isAllowedDestination(String destination) {

        if (destination == null) {
            return false;
        }

        String[] parts = destination.split("/", -1);

        if (parts.length != 4) {
            return false;
        }

        if (!parts[0].isEmpty() || !"topic".equals(parts[1])) {
            return false;
        }

        String topicType = parts[2];
        String resourceId = parts[3];

        // Match-specific topics
        if (ALLOWED_MATCH_TOPICS.contains(topicType)) {

            return ALLOWED_MATCH_IDS.contains(resourceId)
                    || DYNAMIC_MATCH_ID.matcher(resourceId).matches();
        }

        // Series-specific topics
        if (ALLOWED_SERIES_TOPICS.contains(topicType)) {

            return ALLOWED_SERIES_ID.equals(resourceId)
                    || DYNAMIC_SERIES_ID.matcher(resourceId).matches();
        }

        return false;
    }
}