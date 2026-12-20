
package com.aishopping.ai_shopping_assistant.controller;

import com.aishopping.ai_shopping_assistant.dto.ChatRequest;
import com.aishopping.ai_shopping_assistant.dto.ChatResponse;
import com.aishopping.ai_shopping_assistant.service.GeminiChatService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final GeminiChatService geminiChatService;

    @PostMapping("/chat")
    public ChatResponse chatWithGemini(
            @Valid @RequestBody ChatRequest chatRequest) {

        String response = geminiChatService.generateResponse(
                chatRequest.getMessage()
        );

        return new ChatResponse(response);
    }
}
