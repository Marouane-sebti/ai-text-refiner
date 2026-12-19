package com.marouanesebti.textrefiner.controller;

import com.marouanesebti.textrefiner.dto.EvaluationResponse;
import com.marouanesebti.textrefiner.dto.RefineResponse;
import com.marouanesebti.textrefiner.exception.AiServiceException;
import com.marouanesebti.textrefiner.model.Scores;
import com.marouanesebti.textrefiner.model.Tone;
import com.marouanesebti.textrefiner.model.Verdict;
import com.marouanesebti.textrefiner.service.EvaluationService;
import com.marouanesebti.textrefiner.service.TextRefinerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TextRefinerController.class)
class TextRefinerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TextRefinerService textRefinerService;

    @MockitoBean
    private EvaluationService evaluationService;

    @Test
    void refine_validRequest_returns200WithTheRewrite() throws Exception {
        when(textRefinerService.refine("hey", Tone.FORMAL))
                .thenReturn(new RefineResponse("Good day.", Tone.FORMAL, List.of("More formal greeting")));

        mockMvc.perform(post("/api/v1/refine")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "hey", "tone": "FORMAL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refinedText").value("Good day."))
                .andExpect(jsonPath("$.tone").value("FORMAL"))
                .andExpect(jsonPath("$.changes[0]").value("More formal greeting"));
    }

    @Test
    void refine_blankText_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/refine")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "   ", "tone": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.text").value("text must not be empty"))
                .andExpect(jsonPath("$.errors.tone").value("tone is required"));

        verifyNoInteractions(textRefinerService);
    }

    @Test
    void refine_unknownTone_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/refine")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "hello", "tone": "ANGRY"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refine_aiFailure_returns502() throws Exception {
        when(textRefinerService.refine(any(), any()))
                .thenThrow(new AiServiceException("The AI model could not rewrite the text"));

        mockMvc.perform(post("/api/v1/refine")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "hello", "tone": "FORMAL"}
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.title").value("AI service error"))
                .andExpect(jsonPath("$.detail").value("The AI model could not rewrite the text"));
    }

    @Test
    void evaluate_validRequest_returns200WithTheVerdict() throws Exception {
        when(evaluationService.evaluate("hey", "Good day.", Tone.FORMAL))
                .thenReturn(new EvaluationResponse(new Scores(9, 9, 10, 10), 9.5, Verdict.GOOD, "Great"));

        mockMvc.perform(post("/api/v1/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"originalText": "hey", "refinedText": "Good day.", "tone": "FORMAL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scores.meaningPreserved").value(10))
                .andExpect(jsonPath("$.overall").value(9.5))
                .andExpect(jsonPath("$.verdict").value("GOOD"));
    }

    @Test
    void tones_returnsAllTones() throws Exception {
        mockMvc.perform(get("/api/v1/tones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(Tone.values().length))
                .andExpect(jsonPath("$[0]").value("PROFESSIONAL"));
    }
}
