package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.dto.ProductRequest;
import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.entity.Product;
import com.aishopping.ai_shopping_assistant.mapper.ProductDocumentMapper;
import com.aishopping.ai_shopping_assistant.mapper.ProductMapper;
import com.aishopping.ai_shopping_assistant.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductSearchService productSearchService;
    private final ProductDocumentMapper productDocumentMapper;


    // CREATE PRODUCT
    public ProductResponse createProduct(ProductRequest request) {
        Product product =  productMapper.toEntity(request);

        // Save into MySQL
        Product savedProduct = productRepository.save(product);

        // Save in Elasticsearch
        productSearchService.saveProduct(productDocumentMapper.toDocument(savedProduct));

        return productMapper.toResponse(savedProduct);
    }

    // GET ALL PRODUCTS
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // GET PRODUCT BY ID
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(()->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));
        return productMapper.toResponse(product);
    }

    // GET PRODUCTS BY CATEGORY
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    // GET PRODUCT BY BRAND
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrandIgnoreCase(brand);
    }

    // GET PRODUCTS BY PRICE RANGE
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    // PAGINATION
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // SEARCH PRODUCT IN MYSQL
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword,keyword,keyword);
    }

    // FILTER PRODUCTS
    public Page<Product> filterProducts(String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.filterProducts(category,brand,minPrice, maxPrice,pageable);
    }

    // UPDATE PRODUCT
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product existingProduct = productRepository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found with id: " + id));

        existingProduct.setName(request.getName());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStockQuantity(request.getStockQuantity());
        existingProduct.setImageUrl(request.getImageUrl());
        existingProduct.setDescription(request.getDescription());

        // update in mysql
        Product updatedProduct = productRepository.save(existingProduct);

        // update in Elasticsearch
        productSearchService.saveProduct(productDocumentMapper.toDocument(updatedProduct));

        return productMapper.toResponse(updatedProduct);
    }

    // DELETE PRODUCT
    public void deleteProduct(Long id) {
        Product existingProduct = productRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found with id: "  + id));

        // Delete in MySQL
        productRepository.deleteById(id);

        // Delete In Elasticsearch
        productSearchService.deleteProduct(String.valueOf(id));
    }

    // CATEGORY PRODUCT RESPONSES
    public List<ProductResponse> getCategoryProductResponses(String category) {
        return productRepository.findByCategoryIgnoreCase(category)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // BRAND PRODUCT RESPONSES
    public List<ProductResponse> getBrandProductResponse(String brand) {
        return productRepository.findByBrandIgnoreCase(brand)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // PRICE RANGE PRODUCT RESPONSES
    public List<ProductResponse> getPriceRangeProductResponse(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice,maxPrice)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // PAGINATION PRODUCT RESPONSES
    public Page<ProductResponse> getAllProductResponse(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    // SORTED PRODUCT RESPONSES
    public Page<ProductResponse> getSortedProductResponses(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toResponse);
    }

    // SEARCH PRODUCT RESPONSES
    public List<ProductResponse> searchProductResponses(String keyword) {
        return productRepository.findByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword,keyword,keyword)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    // FILTER PRODUCT RESPONSES
    public Page<ProductResponse> filterProductResponses(String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.filterProducts(category,brand, minPrice,maxPrice,pageable)
                .map(productMapper::toResponse);
    }

}
