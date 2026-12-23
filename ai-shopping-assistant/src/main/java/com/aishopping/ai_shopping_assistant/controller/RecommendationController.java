
package com.aishopping.ai_shopping_assistant.controller;

import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import com.aishopping.ai_shopping_assistant.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import com.aishopping.ai_shopping_assistant.service.GeminiChatService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final GeminiChatService geminiChatService;

    @PostMapping
    public ResponseEntity<List<ProductResponse>> recommendProducts(
            @Valid @RequestBody RecommendationRequest request) {

        List<ProductResponse> products =
                recommendationService.recommendProducts(request);

        return ResponseEntity.ok(products);
    }

    @PostMapping("/extract-requirements")
    public ResponseEntity<RecommendationRequest> extractRequirements(@RequestBody String message) {
        RecommendationRequest request = geminiChatService.extractRecommendationRequirements(message);

        return ResponseEntity.ok(request);
    }
}
