package com.aishopping.ai_shopping_assistant.repository;

import com.aishopping.ai_shopping_assistant.dto.ProductResponse;
import com.aishopping.ai_shopping_assistant.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {
    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByBrandIgnoreCase(String brand);

    List<Product> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    );

    List<Product> findByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name,
            String brand,
            String description
    );

    @Query("""
            SELECT p FROM Product p
            WHERE (:category IS NULL OR LOWER(p.category) = LOWER(:category))
            AND (:brand IS NULL OR LOWER(p.brand) = LOWER (:brand))
            AND (:minPrice IS NULL OR p.price >= :minPrice)
            AND (:maxPrice IS NULL OR p.price <= :maxPrice)
            """)
    Page<Product> filterProducts(
            @Param("category") String category,
            @Param("brand") String brand,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );



    @Query("""
    SELECT p FROM Product p
    WHERE LOWER(p.category) = LOWER(:category)
    AND (:brand IS NULL OR LOWER(p.brand) = LOWER(:brand))
    AND (:maxPrice IS NULL OR p.price <= :maxPrice)
    AND (
        :keywords IS NULL
        OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keywords, '%'))
        OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keywords, '%'))
        OR (
            LOWER(p.description) LIKE LOWER(CONCAT('%', 
                REPLACE(:keywords, ' ', '%'), '%'))
        )
    )
    ORDER BY p.price ASC
    """)
    List<Product> findRecommendedProducts(
            @Param("category") String category,
            @Param("brand") String brand,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("keywords") String keywords
    );

}
