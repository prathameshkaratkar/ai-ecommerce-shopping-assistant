
package com.aishopping.ai_shopping_assistant.controller;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import com.aishopping.ai_shopping_assistant.dto.ProductRequest;
import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.mapper.ProductDocumentMapper;
import com.aishopping.ai_shopping_assistant.service.ProductSearchService;
import com.aishopping.ai_shopping_assistant.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;
    private final ProductSearchService productSearchService;

    // Create product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest product) {

        return productService.createProduct(product);
    }

    // Get all products
    @GetMapping
    public List<ProductResponse> getAllProducts() {

        return productService.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {

        return productService.getProductById(id);
    }

    // Get products by brand
    @GetMapping("/brand/{brand}")
    public List<ProductResponse> getProductsByBrand(
            @PathVariable String brand) {

        return productService.getBrandProductResponse(brand);
    }

    // Get products by price range
    @GetMapping("/price-range")
    public List<ProductResponse> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {

        validatePriceRange(minPrice, maxPrice);

        return productService.getPriceRangeProductResponse(
                minPrice, maxPrice
        );
    }

    // Get products by category
    @GetMapping("/category/{category}")
    public List<ProductResponse> getProductsByCategory(
            @PathVariable String category) {

        return productService.getCategoryProductResponses(category);
    }

    // Get products with pagination
    @GetMapping("/page")
    public Page<ProductResponse> getProductWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        validatePageAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size);

        return productService.getAllProductResponse(pageable);
    }

    // Get sorted products
    @GetMapping("/sort")
    public Page<ProductResponse> getSortedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        validatePageAndSize(page, size);
        validateSortField(sortBy);
        validateSortDirection(direction);

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return productService.getSortedProductResponses(pageable);
    }

    // Search products
    @GetMapping("/search")
    public List<ProductResponse> searchProducts(
            @RequestParam String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword cannot be empty"
            );
        }

        return productService.searchProductResponses(keyword.trim());
    }

    // Filter products
    @GetMapping("/filter")
    public Page<ProductResponse> filterProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        validatePageAndSize(page, size);
        validateSortField(sortBy);
        validateSortDirection(direction);

        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot be negative"
            );
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum price cannot be negative"
            );
        }

        if (minPrice != null && maxPrice != null
                && maxPrice.compareTo(minPrice) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum price cannot be less than minimum price"
            );
        }

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        return productService.filterProductResponses(
                category,
                brand,
                minPrice,
                maxPrice,
                pageable
        );
    }

    // Update product
    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest product) {

        return productService.updateProduct(id, product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    // Validate pagination
    private void validatePageAndSize(int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be greater than zero"
            );
        }

        if (size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size cannot exceed 100"
            );
        }
    }

    // Validate sorting field
    private void validateSortField(String sortBy) {

        List<String> allowedFields = List.of(
                "id", "name", "brand", "category", "price"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field. Allowed fields: " + allowedFields
            );
        }
    }

    // Validate sorting direction
    private void validateSortDirection(String direction) {

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sort direction must be either asc or desc"
            );
        }
    }

    // Validate price range
    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (minPrice.compareTo(BigDecimal.ZERO) < 0
                || maxPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prices cannot be negative"
            );
        }

        if (maxPrice.compareTo(minPrice) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum price cannot be less than minimum price"
            );
        }
    }

    // Search Elasticsearch API
    @GetMapping("/elasticsearch/search")
    public List<ProductDocument> searchProductsInElasticsearch(@RequestParam String keyword) {
        return productSearchService.searchProducts(keyword);
    }


    // Bulk index MySQL products into Elasticsearch
    @PostMapping("/elasticsearch/reindex")
    public ResponseEntity<Map<String, Object>> reindexProducts(
            @RequestParam(defaultValue = "500") int batchSize) {

        if (batchSize <= 0 || batchSize > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch size must be between 1 and 1000"
            );
        }

        long totalIndexed =
                productSearchService.indexAllProducts(batchSize);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Products indexed successfully",
                        "totalIndexed", totalIndexed
                )
        );
    }


}
