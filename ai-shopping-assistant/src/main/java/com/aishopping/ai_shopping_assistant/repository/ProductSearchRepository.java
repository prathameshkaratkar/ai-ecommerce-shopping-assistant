
package com.aishopping.ai_shopping_assistant.repository;

import com.aishopping.ai_shopping_assistant.document.ProductDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductSearchRepository
        extends ElasticsearchRepository<ProductDocument, String> {

    @Query("""
            {
              "multi_match": {
                "query": "?0",
                "fields": [
                  "name^3",
                  "brand^2",
                  "category",
                  "description"
                ],
                "type": "best_fields",
                "fuzziness": "AUTO"
              }
            }
            """)
    List<ProductDocument> searchProducts(String keyword);
}
