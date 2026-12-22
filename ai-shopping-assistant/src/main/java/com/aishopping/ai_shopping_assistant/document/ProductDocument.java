package com.aishopping.ai_shopping_assistant.document;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;

@Getter
@Setter
@Document(indexName = "products",createIndex=true)
public class ProductDocument {
    @Id
    private String id;

    @Field(type= FieldType.Text)
    private String name;

    @Field(type= FieldType.Keyword)
    private String brand;

    @Field(type = FieldType.Keyword)
    private String category;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Double)
    private BigDecimal price;

    @Field(type = FieldType.Integer)
    private Integer stockQuantity;

    @Field(type=FieldType.Keyword, index = false)
    private String imageUrl;
}
