
package com.aishopping.ai_shopping_assistant.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class RecommendationRequest {

    @NotBlank(message = "Category is required")
    private String category;

    private String brand;

    @DecimalMin(value = "0.01",
            message = "Maximum price must be greater than zero")
    private BigDecimal maxPrice;

    @Positive(message = "RAM must be greater than zero")
    private Integer minRam;

    private String keywords;
    private String usageIntent;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Integer getMinRam() {
        return minRam;
    }

    public void setMinRam(Integer minRam) {
        this.minRam = minRam;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getUsageIntent() {
        return usageIntent;
    }

    public void setUsageIntent(String usageIntent) {
        this.usageIntent = usageIntent;
    }
}
