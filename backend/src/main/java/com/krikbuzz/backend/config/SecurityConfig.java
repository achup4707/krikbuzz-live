
package com.krikbuzz.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource
    ) throws Exception {

        http

                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource
                        )
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication and WebSocket
                        .requestMatchers(
                                "/api/health",
                                "/api/auth/register",
                                "/api/auth/login",
                                "/ws",
                                "/ws/**"
                        ).permitAll()

                        // Public read-only APIs
                        .requestMatchers(
                                HttpMethod.GET,

                                "/api/matches",
                                "/api/matches/**",

                                "/api/players",
                                "/api/players/**",

                                "/api/teams/squads",
                                "/api/teams/*/players",
                                "/api/teams/*/squad",

                                "/api/leaderboard",
                                "/api/chat/*",

                                "/api/series",
                                "/api/series/**",

                                "/api/schedule",
                                "/api/schedule/**"

                        ).permitAll()

                        // Administrative APIs require JWT
                        // and separate demo-control key
                        .requestMatchers(
                                "/api/admin/**"
                        ).authenticated()

                        // All remaining APIs require JWT
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(
                                Customizer.withDefaults()
                        )
                );

        return http.build();
    }
}
