
package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import com.aishopping.ai_shopping_assistant.entity.Product;
import com.aishopping.ai_shopping_assistant.mapper.ProductDocumentMapper;
import com.aishopping.ai_shopping_assistant.repository.ProductRepository;
import com.aishopping.ai_shopping_assistant.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ProductSearchRepository productSearchRepository;
    private final ProductRepository productRepository;
    private final ProductDocumentMapper productDocumentMapper;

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

    public void deleteAllProducts() {
        productSearchRepository.deleteAll();
    }

    public List<ProductDocument> searchProducts(String keyword) {
        return productSearchRepository.searchProducts(keyword);
    }

    // Bulk indexing: MySQL to Elasticsearch
    public long indexAllProducts(int batchSize) {

        int pageNumber = 0;
        long totalIndexed = 0;

        while (true) {

            Page<Product> productPage =
                    productRepository.findAll(
                            PageRequest.of(pageNumber, batchSize)
                    );

            List<ProductDocument> documents =
                    productPage.getContent()
                            .stream()
                            .map(productDocumentMapper::toDocument)
                            .toList();

            if (documents.isEmpty()) {
                break;
            }

            productSearchRepository.saveAll(documents);

            totalIndexed += documents.size();

            if (!productPage.hasNext()) {
                break;
            }

            pageNumber++;
        }

        return totalIndexed;
    }
}
