package com.marouanesebti.textrefiner.service;

import com.marouanesebti.textrefiner.dto.RefineResponse;
import com.marouanesebti.textrefiner.exception.AiServiceException;
import com.marouanesebti.textrefiner.model.Tone;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TextRefinerServiceTest {

    private TextRefinerService serviceWith(FakeChatModel model) {
        return new TextRefinerService(ChatClient.builder(model), new ClassPathResource("prompts/refine-system.st"));
    }

    @Test
    void refine_returnsTheRewriteFromTheModel() {
        FakeChatModel model = FakeChatModel.answering("""
                {"refinedText": "Could you please send me the report?", "changes": ["Fixed spelling"]}
                """);

        RefineResponse response = serviceWith(model).refine("can u send the report", Tone.PROFESSIONAL);

        assertThat(response.refinedText()).isEqualTo("Could you please send me the report?");
        assertThat(response.tone()).isEqualTo(Tone.PROFESSIONAL);
        assertThat(response.changes()).containsExactly("Fixed spelling");
    }

    @Test
    void refine_sendsTheTextAndTheToneToTheModel() {
        FakeChatModel model = FakeChatModel.answering("""
                {"refinedText": "Hello!", "changes": []}
                """);

        serviceWith(model).refine("hey there", Tone.FRIENDLY);

        String prompt = model.lastPrompt().getContents();
        assertThat(prompt).contains("hey there");
        assertThat(prompt).contains(Tone.FRIENDLY.getDescription());
    }

    @Test
    void refine_throwsWhenTheModelReturnsAnEmptyRewrite() {
        FakeChatModel model = FakeChatModel.answering("""
                {"refinedText": "  ", "changes": []}
                """);

        assertThatThrownBy(() -> serviceWith(model).refine("hello", Tone.FORMAL))
                .isInstanceOf(AiServiceException.class)
                .hasMessageContaining("empty rewrite");
    }

    @Test
    void refine_wrapsModelErrorsInAiServiceException() {
        FakeChatModel model = FakeChatModel.failingWith(new RuntimeException("Connection refused"));

        assertThatThrownBy(() -> serviceWith(model).refine("hello", Tone.FORMAL))
                .isInstanceOf(AiServiceException.class)
                .hasRootCauseMessage("Connection refused");
    }
}
