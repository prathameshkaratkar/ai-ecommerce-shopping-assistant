
package com.aishopping.ai_shopping_assistant.document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Getter
@Setter
@Document(indexName = "products_autocomplete")
public class ProductAutocompleteDocument {

    @Id
    private String id;

    @Field(type = FieldType.Search_As_You_Type)
    private String name;
}
