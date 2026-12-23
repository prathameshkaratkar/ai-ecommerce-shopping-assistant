package com.aishopping.ai_shopping_assistant.controller;



import com.aishopping.ai_shopping_assistant.document.ProductAutocompleteDocument;
import com.aishopping.ai_shopping_assistant.service.ProductAutocompleteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products/autocomplete")
@RequiredArgsConstructor
public class ProductAutocompleteController {

    private final ProductAutocompleteService autocompleteService;

    // Search product suggestions
    @GetMapping
    public ResponseEntity<List<ProductAutocompleteDocument>> autocomplete(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                autocompleteService.autocomplete(keyword)
        );
    }

    // Bulk index MySQL products into autocomplete index
    @PostMapping("/reindex")
    public ResponseEntity<Map<String, Object>> reindexProducts(
            @RequestParam(defaultValue = "500") int batchSize) {

        if (batchSize <= 0 || batchSize > 1000) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Batch size must be between 1 and 1000")
            );
        }

        long totalIndexed =
                autocompleteService.indexAllProducts(batchSize);

        return ResponseEntity.status(HttpStatus.OK).body(
                Map.of(
                        "message", "Autocomplete products indexed successfully",
                        "totalIndexed", totalIndexed
                )
        );
    }
}

