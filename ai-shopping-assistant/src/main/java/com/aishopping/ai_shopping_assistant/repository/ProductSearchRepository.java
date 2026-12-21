package com.aishopping.ai_shopping_assistant.repository;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument,String> {
}
