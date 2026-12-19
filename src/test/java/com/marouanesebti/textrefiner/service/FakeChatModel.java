package com.marouanesebti.textrefiner.service;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

/**
 * A fake AI model for tests: returns a fixed answer (or throws) instead of calling a real model.
 */
class FakeChatModel implements ChatModel {

    private final String answer;
    private final RuntimeException error;
    private Prompt lastPrompt;

    private FakeChatModel(String answer, RuntimeException error) {
        this.answer = answer;
        this.error = error;
    }

    static FakeChatModel answering(String answer) {
        return new FakeChatModel(answer, null);
    }

    static FakeChatModel failingWith(RuntimeException error) {
        return new FakeChatModel(null, error);
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        this.lastPrompt = prompt;
        if (error != null) {
            throw error;
        }
        return new ChatResponse(List.of(new Generation(new AssistantMessage(answer))));
    }

    Prompt lastPrompt() {
        return lastPrompt;
    }
}