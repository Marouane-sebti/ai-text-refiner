package com.marouanesebti.textrefiner.service;

import com.marouanesebti.textrefiner.dto.EvaluationResponse;
import com.marouanesebti.textrefiner.exception.AiServiceException;
import com.marouanesebti.textrefiner.model.JudgeResult;
import com.marouanesebti.textrefiner.model.Scores;
import com.marouanesebti.textrefiner.model.Tone;
import com.marouanesebti.textrefiner.model.Verdict;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 10;
    private static final double GOOD_OVERALL = 7.0;
    private static final int GOOD_MEANING = 7;

    private final ChatClient chatClient;
    private final Resource systemPrompt;

    public EvaluationService(ChatClient.Builder chatClientBuilder,
                             @Value("classpath:prompts/evaluate-system.st") Resource systemPrompt) {
        this.chatClient = chatClientBuilder.build();
        this.systemPrompt = systemPrompt;
    }

    public EvaluationResponse evaluate(String originalText, String refinedText, Tone tone) {
        JudgeResult result;
        try {
            result = chatClient.prompt()
                    .system(s -> s.text(systemPrompt).param("tone", tone.getDescription()))
                    .user(u -> u.text("ORIGINAL:\n{original}\n\nREWRITTEN:\n{refined}")
                            .param("original", originalText)
                            .param("refined", refinedText))
                    .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
                    .call()
                    .entity(JudgeResult.class);
        } catch (RuntimeException e) {
            throw new AiServiceException("The AI model could not evaluate the text", e);
        }

        if (result == null) {
            throw new AiServiceException("The AI model returned an empty evaluation");
        }

        Scores scores = new Scores(
                clamp(result.clarity()),
                clamp(result.toneMatch()),
                clamp(result.meaningPreserved()),
                clamp(result.grammar()));

        double overall = Math.round(scores.average() * 10) / 10.0;
        Verdict verdict = overall >= GOOD_OVERALL && scores.meaningPreserved() >= GOOD_MEANING
                ? Verdict.GOOD
                : Verdict.NEEDS_REVIEW;

        return new EvaluationResponse(scores, overall, verdict, result.feedback());
    }

    private int clamp(int score) {
        return Math.clamp(score, MIN_SCORE, MAX_SCORE);
    }
}