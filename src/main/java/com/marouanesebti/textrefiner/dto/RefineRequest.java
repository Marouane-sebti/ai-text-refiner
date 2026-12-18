package com.marouanesebti.textrefiner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.marouanesebti.textrefiner.model.Tone;

public record RefineRequest(    @NotBlank(message = "text must not be empty")
                                @Size(max = 2000, message = "text must be at most 2000 characters")
                                String text,

                                @NotNull(message = "tone is required")
                                Tone tone) {

}
