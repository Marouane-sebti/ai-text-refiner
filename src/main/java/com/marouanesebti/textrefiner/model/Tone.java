package com.marouanesebti.textrefiner.model;

public enum Tone {

    PROFESSIONAL("clear, polished and appropriate for work"),
    FORMAL("formal and respectful, without contractions or slang"),
    FRIENDLY("warm, friendly and conversational"),
    CONCISE("as short as possible while keeping every key point"),
    PERSUASIVE("confident and convincing, with a clear call to action"),
    SIMPLE("simple, using plain words a 12-year-old would understand");

    private final String description;

    Tone(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
