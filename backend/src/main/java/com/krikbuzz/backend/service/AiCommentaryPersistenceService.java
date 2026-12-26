package com.krikbuzz.backend.service;

import com.krikbuzz.backend.dto.MatchUpdate;
import com.krikbuzz.backend.entity.BallEvent;
import com.krikbuzz.backend.repository.BallEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AiCommentaryPersistenceService {

    private final BallEventRepository ballEventRepository;

    public AiCommentaryPersistenceService(
            BallEventRepository ballEventRepository) {

        this.ballEventRepository = ballEventRepository;
    }

    @Transactional
    public boolean saveCommentary(
            MatchUpdate update, String commentary) {

        if (commentary == null
                || commentary.isBlank()
                || commentary.length() > 1000) {

            return false;
        }

        Optional<BallEvent> result =
                ballEventRepository
                        .findByMatchIdAndBallNumberAndTimestamp(
                                update.matchId(),
                                update.ballNumber(),
                                update.timestamp()
                        );

        if (result.isEmpty()) {
            return false;
        }

        BallEvent ballEvent = result.get();

        ballEvent.setAiCommentary(commentary);

        ballEventRepository.save(ballEvent);

        System.out.println(
                "AI COMMENTARY SAVED | Ball "
                        + update.ballNumber()
        );

        return true;
    }
}