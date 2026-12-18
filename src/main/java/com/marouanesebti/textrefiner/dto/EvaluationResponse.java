package com.marouanesebti.textrefiner.dto;

import com.marouanesebti.textrefiner.model.Scores;
import com.marouanesebti.textrefiner.model.Verdict;

public record EvaluationResponse(Scores scores, double overall, Verdict verdict, String feedback) {
}