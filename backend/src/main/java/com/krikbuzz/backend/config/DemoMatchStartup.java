package com.krikbuzz.backend.config;

import com.krikbuzz.backend.entity.Match;
import com.krikbuzz.backend.repository.MatchRepository;
import com.krikbuzz.backend.service.MatchLifecycleService;
import com.krikbuzz.backend.util.CricketRules;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class DemoMatchStartup implements CommandLineRunner {

    private final MatchRepository matchRepository;

    private final MatchLifecycleService matchLifecycleService;

    @Value("${demo.auto-start:false}")
    private boolean autoStart;

    public DemoMatchStartup(
            MatchRepository matchRepository,
            MatchLifecycleService matchLifecycleService) {

        this.matchRepository = matchRepository;
        this.matchLifecycleService = matchLifecycleService;
    }

    @Override
    public void run(String... args) {

        if (!autoStart) {

            System.out.println(
                    "Demo match automatic startup is disabled."
            );

            return;
        }

        Match match = matchRepository
                .findById("demo")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Demo match not found"
                        ));

        if (CricketRules.UPCOMING.equals(
                match.getStatus())) {

            matchLifecycleService.startMatch(
                    match.getId()
            );

            System.out.println(
                    "Demo match started successfully."
            );

        } else if (CricketRules.LIVE.equals(
                match.getStatus())) {

            System.out.println(
                    "Resuming existing live demo match."
            );

        } else if (CricketRules.COMPLETED.equals(
                match.getStatus())) {

            System.out.println(
                    "Demo match already completed. "
                            + "Existing results preserved."
            );
        }
    }
}