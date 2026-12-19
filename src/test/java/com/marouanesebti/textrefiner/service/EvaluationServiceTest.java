package com.marouanesebti.textrefiner.service;

import com.marouanesebti.textrefiner.dto.EvaluationResponse;
import com.marouanesebti.textrefiner.exception.AiServiceException;
import com.marouanesebti.textrefiner.model.Scores;
import com.marouanesebti.textrefiner.model.Tone;
import com.marouanesebti.textrefiner.model.Verdict;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EvaluationServiceTest {

    private EvaluationResponse evaluateWithModelAnswer(String json) {
        FakeChatModel model = FakeChatModel.answering(json);
        EvaluationService service = new EvaluationService(
                ChatClient.builder(model), new ClassPathResource("prompts/evaluate-system.st"));
        return service.evaluate("original text", "refined text", Tone.PROFESSIONAL);
    }

    @Test
    void evaluate_highScores_giveGoodVerdict() {
        EvaluationResponse response = evaluateWithModelAnswer("""
                {"clarity": 9, "toneMatch": 8, "meaningPreserved": 10, "grammar": 10, "feedback": "Great"}
                """);

        assertThat(response.scores()).isEqualTo(new Scores(9, 8, 10, 10));
        assertThat(response.overall()).isEqualTo(9.3);
        assertThat(response.verdict()).isEqualTo(Verdict.GOOD);
        assertThat(response.feedback()).isEqualTo("Great");
    }

    @Test
    void evaluate_lowMeaningScore_needsReviewEvenWithAGoodAverage() {
        EvaluationResponse response = evaluateWithModelAnswer("""
                {"clarity": 10, "toneMatch": 10, "meaningPreserved": 6, "grammar": 10, "feedback": "Adds facts"}
                """);

        assertThat(response.overall()).isEqualTo(9.0);
        assertThat(response.verdict()).isEqualTo(Verdict.NEEDS_REVIEW);
    }

    @Test
    void evaluate_lowAverage_needsReview() {
        EvaluationResponse response = evaluateWithModelAnswer("""
                {"clarity": 4, "toneMatch": 1, "meaningPreserved": 7, "grammar": 3, "feedback": "Wrong tone"}
                """);

        assertThat(response.verdict()).isEqualTo(Verdict.NEEDS_REVIEW);
    }

    @Test
    void evaluate_clampsScoresOutsideOneToTen() {
        EvaluationResponse response = evaluateWithModelAnswer("""
                {"clarity": 15, "toneMatch": 0, "meaningPreserved": -3, "grammar": 11, "feedback": "Odd"}
                """);

        assertThat(response.scores()).isEqualTo(new Scores(10, 1, 1, 10));
    }

    @Test
    void evaluate_wrapsModelErrorsInAiServiceException() {
        FakeChatModel model = FakeChatModel.failingWith(new RuntimeException("Connection refused"));
        EvaluationService service = new EvaluationService(
                ChatClient.builder(model), new ClassPathResource("prompts/evaluate-system.st"));

        assertThatThrownBy(() -> service.evaluate("a", "b", Tone.FORMAL))
                .isInstanceOf(AiServiceException.class);
    }
}
