package com.marouanesebti.textrefiner.model;

public record Scores(int clarity, int toneMatch, int meaningPreserved, int grammar) {

    public double average() {
        return (clarity + toneMatch + meaningPreserved + grammar) / 4.0;
    }
}