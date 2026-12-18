package com.marouanesebti.textrefiner.dto;

import com.marouanesebti.textrefiner.model.Tone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EvaluateRequest(
        @NotBlank(message = "originalText must not be empty")
        @Size(max = 2000, message = "originalText must be at most 2000 characters")
        String originalText,

        @NotBlank(message = "refinedText must not be empty")
        @Size(max = 4000, message = "refinedText must be at most 4000 characters")
        String refinedText,

        @NotNull(message = "tone is required")
        Tone tone
) {
}