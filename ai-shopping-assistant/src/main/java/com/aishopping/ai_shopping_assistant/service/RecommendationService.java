
package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import com.aishopping.ai_shopping_assistant.entity.Product;
import com.aishopping.ai_shopping_assistant.mapper.ProductMapper;
import com.aishopping.ai_shopping_assistant.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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

        String usageIntent = request.getUsageIntent();

        if (usageIntent != null && !usageIntent.isBlank()) {

            products = products.stream()

                    // Remove products without matching usage specifications
                    .filter(product ->
                            getUsageScore(product, usageIntent) > 0
                    )

                    // Show the most relevant products first
                    .sorted(
                            Comparator.comparingInt(
                                    (Product product) -> getUsageScore(
                                            product,
                                            usageIntent
                                    )
                            ).reversed()
                    )
                    .toList();
        }

        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }

    private int getUsageScore(Product product, String usageIntent) {

        String description = product.getDescription();

        if (description == null) {
            description = "";
        }

        description = description.toLowerCase(Locale.ROOT);

        return switch (usageIntent.toUpperCase(Locale.ROOT)) {

            case "PROGRAMMING" -> {
                int score = 0;

                if (description.contains("i5")
                        || description.contains("i7")
                        || description.contains("ryzen 5")
                        || description.contains("ryzen 7")) {
                    score += 3;
                }

                if (hasMinimumRam(description, 16)) {
                    score += 3;
                }

                if (description.contains("ssd")) {
                    score += 2;
                }

                yield score;
            }


            case "GAMING" -> {

                // A gaming recommendation must have GPU evidence.
                boolean hasDedicatedGpu =
                        description.contains("rtx")
                                || description.contains("gtx")
                                || description.contains("dedicated gpu")
                                || description.contains("radeon rx");

                if (!hasDedicatedGpu) {
                    yield 0;
                }

                int score = 5;

                if (hasMinimumRam(description, 16)) {
                    score += 2;
                }

                if (description.contains("ryzen 5")
                        || description.contains("ryzen 7")
                        || description.contains("i5")
                        || description.contains("i7")) {
                    score += 2;
                }

                yield score;
            }


            case "STUDENT" -> {
                int score = 0;

                if (description.contains("i5")
                        || description.contains("i3")
                        || description.contains("ryzen")) {
                    score += 2;
                }

                if (hasMinimumRam(description, 8)) {
                    score += 2;
                }

                if (description.contains("ssd")) {
                    score += 2;
                }

                yield score;
            }

            case "OFFICE" -> {
                int score = 0;

                if (description.contains("i5")
                        || description.contains("i3")
                        || description.contains("ryzen")) {
                    score += 2;
                }

                if (hasMinimumRam(description, 8)) {
                    score += 2;
                }

                if (description.contains("ssd")) {
                    score += 2;
                }

                yield score;
            }

            default -> 0;
        };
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
