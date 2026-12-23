
package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import com.aishopping.ai_shopping_assistant.entity.Product;
import com.aishopping.ai_shopping_assistant.mapper.ProductMapper;
import com.aishopping.ai_shopping_assistant.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    private static final Pattern RAM_PATTERN =
            Pattern.compile("(\\d+)\\s*GB\\s*RAM",
                    Pattern.CASE_INSENSITIVE);

    public List<ProductResponse> recommendProducts(
            RecommendationRequest request) {

        String category = request.getCategory().trim();

        String brand = request.getBrand();

        if (brand != null && brand.isBlank()) {
            brand = null;
        }

        String keywords = request.getKeywords();

        if (keywords != null && keywords.isBlank()) {
            keywords = null;
        }

        List<Product> products =
                productRepository.findRecommendedProducts(
                        category,
                        brand,
                        request.getMaxPrice(),
                        keywords
                );

        products = products.stream()
                .filter(product -> product.getStockQuantity() != null)
                .filter(product -> product.getStockQuantity() > 0)
                .toList();

        if (request.getMinRam() != null) {
            products = products.stream()
                    .filter(product -> hasMinimumRam(
                            product.getDescription(),
                            request.getMinRam()
                    ))
                    .toList();
        }

        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }

    private boolean hasMinimumRam(String description, int minRam) {

        if (description == null) {
            return false;
        }

        Matcher matcher = RAM_PATTERN.matcher(description);

        while (matcher.find()) {
            int availableRam = Integer.parseInt(matcher.group(1));

            if (availableRam >= minRam) {
                return true;
            }
        }

        return false;
    }
}
