package com.marouanesebti.textrefiner.controller;

import com.marouanesebti.textrefiner.dto.RefineRequest;
import com.marouanesebti.textrefiner.dto.RefineResponse;
import com.marouanesebti.textrefiner.model.Tone;
import com.marouanesebti.textrefiner.service.TextRefinerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1")
public class TextRefinerController {

    private final TextRefinerService textRefinerService;

    public TextRefinerController(TextRefinerService textRefinerService) {
        this.textRefinerService = textRefinerService;
    }

    @PostMapping("/refine")
    public RefineResponse refine(@Valid @RequestBody RefineRequest request) {
        return textRefinerService.refine(request.text(), request.tone());
    }

    @GetMapping("/tones")
    public Tone[] tones() {
        return Tone.values();
    }
}
