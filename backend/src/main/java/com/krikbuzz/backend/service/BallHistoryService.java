
package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.RecentDelivery;
import com.krikbuzz.backend.entity.BallEvent;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.repository.BallEventRepository;
import com.krikbuzz.backend.repository.MatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class BallHistoryService {

    private final BallEventRepository ballEventRepository;
    private final MatchRepository matchRepository;

    public BallHistoryService(
            BallEventRepository ballEventRepository,
            MatchRepository matchRepository) {

        this.ballEventRepository = ballEventRepository;
        this.matchRepository = matchRepository;
    }

    // Retrieve all deliveries of a match
    public List<RecentDelivery> getMatchHistory(
            String matchId) {

        validateMatch(matchId);

        return ballEventRepository
                .findByMatchIdOrderByBallNumberAsc(matchId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Retrieve deliveries of a particular innings
    public List<RecentDelivery> getInningsHistory(
            String matchId,
            int inningsNumber) {

        validateMatch(matchId);

        if (inningsNumber != 1 && inningsNumber != 2) {

            throw new IllegalArgumentException(
                    "Innings number must be 1 or 2"
            );
        }

        return ballEventRepository
                .findByMatchIdAndInningsNumberOrderByInningsBallNumberAsc(
                        matchId,
                        inningsNumber
                )
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Retrieve all wickets
    public List<RecentDelivery> getWickets(
            String matchId) {

        validateMatch(matchId);

        return ballEventRepository
                .findByMatchIdAndWicketTrueOrderByBallNumberAsc(
                        matchId
                )
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Retrieve all fours and sixes
    public List<RecentDelivery> getBoundaries(
            String matchId) {

        validateMatch(matchId);

        return ballEventRepository
                .findByMatchIdAndRunsInOrderByBallNumberAsc(
                        matchId,
                        List.of(4, 6)
                )
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    private void validateMatch(String matchId) {

        if (!matchRepository.existsById(matchId)) {

            throw new IllegalArgumentException(
                    "Match not found: " + matchId
            );
        }
    }

    private RecentDelivery convertToDto(BallEvent event) {

        return new RecentDelivery(

                event.getBallNumber(),
                event.getInningsNumber(),
                event.getInningsBallNumber(),
                event.getOverNumber(),

                playerId(event.getBatter()),
                playerName(event.getBatter()),
                playerId(event.getBowler()),
                playerName(event.getBowler()),

                event.getRuns(),
                event.isWicket(),
                event.getOutcome(),

                playerId(event.getDismissedPlayer()),
                playerName(event.getDismissedPlayer()),
                event.getDismissalType(),

                event.getTotalRuns(),
                event.getTotalWickets(),

                event.getCommentary(),
                event.getAiCommentary(),

                event.getTimestamp()
        );
    }

    private String playerId(Player player) {

        return player == null ? null : player.getId();
    }

    private String playerName(Player player) {

        return player == null ? null : player.getName();
    }
}
