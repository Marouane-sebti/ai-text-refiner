package com.marouanesebti.textrefiner.controller;

import com.marouanesebti.textrefiner.dto.RefineRequest;
import com.marouanesebti.textrefiner.dto.RefineResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
public class TextRefinerController {

    private final ChatClient chatClient;
    public TextRefinerController(ChatClient.Builder chatClientBuilder)
    {
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping("/refine")
    public RefineResponse refine(@RequestBody RefineRequest request)
    {
        String refined = chatClient.prompt().system("""
           You are a professional editor. Rewrite the user's text in a clear,
           polished and professional tone. Keep the original meaning and language.
                                     Fix grammar and spelling. Return only the rewritten text, no explanation.""")
                .user(request.text())
                .call()
                .content();
        return new RefineResponse(refined);
    }
}
