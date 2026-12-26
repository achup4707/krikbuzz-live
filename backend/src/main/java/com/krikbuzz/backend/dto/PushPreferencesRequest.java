package com.krikbuzz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PushPreferencesRequest(

        @NotBlank
        @Size(max = 2048)
        String endpoint,

        boolean wicketEnabled,
        boolean sixEnabled,
        boolean resultEnabled

) {
}