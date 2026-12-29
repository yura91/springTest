package com.example.springlearning.dto;

public record CreateOrderInput(
        String product,
        Integer quantity,
        Long customerId
) {
}
