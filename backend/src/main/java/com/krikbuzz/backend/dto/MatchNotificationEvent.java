package com.krikbuzz.backend.dto;

import java.time.Instant;

public record MatchNotificationEvent(

        String eventId,
        String matchId,
        String eventType,

        String title,
        String message,

        String teamName,
        String playerId,
        String playerName,

        int inningsNumber,
        int ballNumber,

        int runs,
        int wickets,
        String overs,

        String winner,
        String result,

        Instant timestamp

) {

    public static final String WICKET = "WICKET";
    public static final String SIX = "SIX";
    public static final String MATCH_RESULT = "MATCH_RESULT";

    // Create wicket notification
    public static MatchNotificationEvent fromWicket(
            MatchUpdate update) {

        return new MatchNotificationEvent(

                update.matchId() + "-WICKET-"
                        + update.ballNumber(),

                update.matchId(),
                WICKET,

                "WICKET!",
                update.commentary(),

                update.deliveryBattingTeam(),
                update.dismissedPlayerId(),
                update.dismissedPlayerName(),

                update.inningsNumber(),
                update.ballNumber(),

                update.deliveryTotalRuns(),
                update.deliveryTotalWickets(),
                update.overNumber(),

                null,
                null,

                update.timestamp()
        );
    }

    // Create six notification
    public static MatchNotificationEvent fromSix(
            MatchUpdate update) {

        return new MatchNotificationEvent(

                update.matchId() + "-SIX-"
                        + update.ballNumber(),

                update.matchId(),
                SIX,

                "MASSIVE SIX!",
                update.commentary(),

                update.deliveryBattingTeam(),
                update.batterId(),
                update.batterName(),

                update.inningsNumber(),
                update.ballNumber(),

                update.deliveryTotalRuns(),
                update.deliveryTotalWickets(),
                update.overNumber(),

                null,
                null,

                update.timestamp()
        );
    }

    // Create match result notification
    public static MatchNotificationEvent fromMatchResult(
            MatchUpdate update) {

        String title = update.winner() == null
                ? "MATCH TIED!"
                : update.winner().toUpperCase(
                java.util.Locale.ROOT
        ) + " WINS!";

        return new MatchNotificationEvent(

                update.matchId() + "-MATCH_RESULT",

                update.matchId(),
                MATCH_RESULT,

                title,
                update.result(),

                update.winner(),
                null,
                null,

                update.inningsNumber(),
                update.ballNumber(),

                update.deliveryTotalRuns(),
                update.deliveryTotalWickets(),
                update.overNumber(),

                update.winner(),
                update.result(),

                update.timestamp()
        );
    }
}