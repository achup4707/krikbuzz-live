package com.krikbuzz.backend.dto;

public record AskResponse(
        String matchId,
        String question,
        String answer,
        String source
) {
}