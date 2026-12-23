
package com.aishopping.ai_shopping_assistant.repository;

import com.aishopping.ai_shopping_assistant.document.ProductAutocompleteDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductAutocompleteRepository
        extends ElasticsearchRepository<ProductAutocompleteDocument, String> {

    @Query("""
            {
              "multi_match": {
                "query": "?0",
                "type": "bool_prefix",
                "fields": [
                  "name",
                  "name._2gram",
                  "name._3gram"
                ]
              }
            }
            """)
    List<ProductAutocompleteDocument> autocomplete(String keyword);
}
