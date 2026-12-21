package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import com.aishopping.ai_shopping_assistant.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductSearchService {
    private final ProductSearchRepository productSearchRepository;



    public ProductDocument saveProduct(ProductDocument productDocument) {
        return productSearchRepository.save(productDocument);
    }

    public Optional<ProductDocument> getProductById(String id) {
        return productSearchRepository.findById(id);
    }

    public Iterable<ProductDocument> getAllProducts() {
        return productSearchRepository.findAll();
    }

    public void deleteProduct(String id) {
        productSearchRepository.deleteById(id);
    }
}
