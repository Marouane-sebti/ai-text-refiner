package com.marouanesebti.textrefiner.controller;

import com.marouanesebti.textrefiner.dto.EvaluateRequest;
import com.marouanesebti.textrefiner.dto.EvaluationResponse;
import com.marouanesebti.textrefiner.dto.RefineRequest;
import com.marouanesebti.textrefiner.dto.RefineResponse;
import com.marouanesebti.textrefiner.model.Tone;
import com.marouanesebti.textrefiner.service.EvaluationService;
import com.marouanesebti.textrefiner.service.TextRefinerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class TextRefinerController {

    private final TextRefinerService textRefinerService;
    private final EvaluationService evaluationService;

    public TextRefinerController(TextRefinerService textRefinerService, EvaluationService evaluationService) {
        this.textRefinerService = textRefinerService;
        this.evaluationService = evaluationService;
    }

    @PostMapping("/refine")
    public RefineResponse refine(@Valid @RequestBody RefineRequest request) {
        return textRefinerService.refine(request.text(), request.tone());
    }

    @GetMapping("/tones")
    public Tone[] tones() {
        return Tone.values();
    }

    @PostMapping("/evaluate")
    public EvaluationResponse evaluate(@Valid @RequestBody EvaluateRequest request) {
        return evaluationService.evaluate(request.originalText(), request.refinedText(), request.tone());
    }
}
