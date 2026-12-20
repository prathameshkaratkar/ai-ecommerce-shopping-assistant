package com.aishopping.ai_shopping_assistant.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.aspectj.bridge.IMessage;

import java.math.BigDecimal;

@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Category is required")
    private String category;

    @Size(message = "Description cannot exceed 2000 characters", max=2000)
    private String description;

    @NotNull(message="Price is required")
    @DecimalMin(value="0.01",message="Price must be greater than zero")
    @Digits(integer=8, fraction=2,message="Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;

    @NotNull(message = "Stock quantity is required")
    @PositiveOrZero(message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    private String imageUrl;

}
