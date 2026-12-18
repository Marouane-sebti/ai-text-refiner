package com.marouanesebti.textrefiner.model;

public record JudgeResult(int clarity, int toneMatch, int meaningPreserved, int grammar, String feedback) {
}