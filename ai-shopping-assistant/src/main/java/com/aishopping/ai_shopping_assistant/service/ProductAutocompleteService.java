
package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.document.ProductAutocompleteDocument;
import com.aishopping.ai_shopping_assistant.entity.Product;
import com.aishopping.ai_shopping_assistant.mapper.ProductDocumentMapper;
import com.aishopping.ai_shopping_assistant.repository.ProductAutocompleteRepository;
import com.aishopping.ai_shopping_assistant.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductAutocompleteService {

    private final ProductAutocompleteRepository autocompleteRepository;
    private final ProductRepository productRepository;
    private final ProductDocumentMapper productDocumentMapper;

    public ProductAutocompleteDocument saveProduct(
            ProductAutocompleteDocument document) {

        return autocompleteRepository.save(document);
    }

    public List<ProductAutocompleteDocument> getAllProducts() {

        return (List<ProductAutocompleteDocument>)
                autocompleteRepository.findAll();
    }

    public List<ProductAutocompleteDocument> autocomplete(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return autocompleteRepository.autocomplete(keyword.trim());
    }

    public long indexAllProducts(int batchSize) {

        int pageNumber = 0;
        long totalIndexed = 0;

        while (true) {

            Page<Product> productPage =
                    productRepository.findAll(
                            PageRequest.of(pageNumber, batchSize)
                    );

            List<ProductAutocompleteDocument> documents =
                    productPage.getContent()
                            .stream()
                            .map(product -> {
                                ProductAutocompleteDocument document =
                                        new ProductAutocompleteDocument();

                                document.setId(
                                        String.valueOf(product.getId())
                                );

                                document.setName(product.getName());

                                return document;
                            })
                            .toList();

            if (documents.isEmpty()) {
                break;
            }

            autocompleteRepository.saveAll(documents);

            totalIndexed += documents.size();

            if (!productPage.hasNext()) {
                break;
            }

            pageNumber++;
        }

        return totalIndexed;
    }
}
