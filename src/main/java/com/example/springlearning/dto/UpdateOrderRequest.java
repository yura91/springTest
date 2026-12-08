package com.example.springlearning.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UpdateOrderRequest {

    @NotBlank(message = "Product cannot be empty")
    private String product;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public String getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }


    // Getters and setters
}
