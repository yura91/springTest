package com.example.springlearning.dto;

public class OrderResponse {

    private Long id;
    private String product;
    private Integer quantity;
    private String status;

    public OrderResponse(Long id, String product, Integer quantity, String status) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }
}
