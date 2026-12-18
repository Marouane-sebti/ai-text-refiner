package com.marouanesebti.textrefiner.dto;

import com.marouanesebti.textrefiner.model.Tone;

import java.util.List;

public record RefineResponse(String refinedText, Tone tone, List<String> changes) {
}
