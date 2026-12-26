package com.krikbuzz.backend.service;

import com.krikbuzz.backend.entity.BallEvent;
import com.krikbuzz.backend.entity.Player;

import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class BallCommentaryService {

    public String generateCommentary(BallEvent ballEvent) {

        String batter = getPlayerName(
                ballEvent.getBatter(), "The batter"
        );

        String bowler = getPlayerName(
                ballEvent.getBowler(), "The bowler"
        );

        String commentary;

        if (ballEvent.isWicket()) {

            commentary = generateWicketCommentary(
                    batter, bowler
            );

        } else {

            commentary = switch (ballEvent.getRuns()) {

                case 0 -> choose(
                        bowler + " to " + batter + ", no run.",
                        "Dot ball! " + bowler
                                + " keeps " + batter + " quiet.",
                        batter + " is unable to score."
                );

                case 1 -> choose(
                        bowler + " to " + batter
                                + ", one run.",
                        batter + " picks up a single.",
                        "A single for " + batter + "."
                );

                case 2 -> choose(
                        batter + " collects two runs.",
                        bowler + " to " + batter
                                + ", two runs.",
                        "Two more runs for " + batter + "."
                );

                case 3 -> choose(
                        batter + " picks up three runs.",
                        bowler + " to " + batter
                                + ", three runs."
                );

                case 4 -> choose(
                        "FOUR! " + batter
                                + " finds the boundary.",
                        "BOUNDARY! Four runs for "
                                + batter + ".",
                        batter + " hits " + bowler
                                + " for four!"
                );

                case 6 -> choose(
                        "SIX! " + batter
                                + " clears the boundary!",
                        "Maximum! Six runs for "
                                + batter + ".",
                        batter + " hits " + bowler
                                + " for a massive six!"
                );

                default -> batter + " scores "
                        + ballEvent.getRuns() + " runs.";
            };
        }

        return commentary;
    }

    private String generateWicketCommentary(
            String batter, String bowler) {

        return choose(
                "WICKET! " + bowler
                        + " bowls " + batter + "!",

                "BOWLED! " + batter
                        + " is dismissed by " + bowler + ".",

                "OUT! " + bowler
                        + " takes the wicket of "
                        + batter + "."
        );
    }

    private String getPlayerName(
            Player player, String defaultName) {

        if (player == null
                || player.getName() == null
                || player.getName().isBlank()) {

            return defaultName;
        }

        return player.getName();
    }

    private String choose(String... options) {

        int index = ThreadLocalRandom.current()
                .nextInt(options.length);

        return options[index];
    }
}