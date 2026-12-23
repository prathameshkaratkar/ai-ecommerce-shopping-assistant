
package com.aishopping.ai_shopping_assistant.controller;

import com.aishopping.ai_shopping_assistant.dto.ChatRequest;
import com.aishopping.ai_shopping_assistant.dto.ChatResponse;
import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import com.aishopping.ai_shopping_assistant.service.GeminiChatService;
import com.aishopping.ai_shopping_assistant.service.RecommendationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final GeminiChatService geminiChatService;
    private final RecommendationService recommendationService;

    @PostMapping("/chat")
    public ChatResponse chatWithGemini(
            @Valid @RequestBody ChatRequest chatRequest) {

        String response = geminiChatService.generateResponse(
                chatRequest.getMessage()
        );

        return new ChatResponse(response);
    }

    @PostMapping("/recommend")
    public ResponseEntity<?> recommendProducts(
            @Valid @RequestBody ChatRequest chatRequest) {

        // Step 1: Extract requirements using Gemini
        RecommendationRequest requirements =
                geminiChatService.extractRecommendationRequirements(
                        chatRequest.getMessage()
                );

        // Step 2: Validate category
        if (requirements.getCategory() == null ||
                requirements.getCategory().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please specify the product category.");
        }

        // Step 3: Find matching products
        List<ProductResponse> products =
                recommendationService.recommendProducts(requirements);

        // Step 4: Return recommendations
        return ResponseEntity.ok(products);
    }
}
