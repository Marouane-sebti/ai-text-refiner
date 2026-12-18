package com.marouanesebti.textrefiner.service;

import com.marouanesebti.textrefiner.dto.RefineResponse;
import com.marouanesebti.textrefiner.exception.AiServiceException;
import com.marouanesebti.textrefiner.model.RefineResult;
import com.marouanesebti.textrefiner.model.Tone;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;

@Service
public class TextRefinerService {

    private final ChatClient chatClient;
    private final Resource systemPrompt;

    public TextRefinerService(ChatClient.Builder chatClientBuilder,
                              @Value("classpath:prompts/refine-system.st") Resource systemPrompt) {
        this.chatClient = chatClientBuilder.build();
        this.systemPrompt = systemPrompt;
    }

    public RefineResponse refine(String text, Tone tone) {
        RefineResult result;
        try {
            result = chatClient.prompt()
                    .system(s -> s.text(systemPrompt).param("tone", tone.getDescription()))
                    .user(u -> u.text("Text to rewrite:\n{text}").param("text", text))
                    .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
                    .call()
                    .entity(RefineResult.class);
        } catch (RuntimeException e) {
            throw new AiServiceException("The AI model could not rewrite the text", e);
        }

        if (result == null || result.refinedText() == null || result.refinedText().isBlank()) {
            throw new AiServiceException("The AI model returned an empty rewrite");
        }

        return new RefineResponse(result.refinedText(), tone, result.changes());
    }
}
