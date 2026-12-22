package com.aishopping.ai_shopping_assistant.mapper;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import com.aishopping.ai_shopping_assistant.entity.Product;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.stereotype.Component;

@Component
public class ProductDocumentMapper {
    public ProductDocument toDocument(Product product) {
        ProductDocument document = new ProductDocument();

        document.setId(String.valueOf(product.getId()));
        document.setName(product.getName());
        document.setBrand(product.getBrand());
        document.setCategory(product.getCategory());
        document.setDescription(product.getDescription());
        document.setPrice(product.getPrice());
        document.setStockQuantity(product.getStockQuantity());
        document.setImageUrl(product.getImageUrl());

        return document;
    }

}
