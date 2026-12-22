package com.example.springlearning.event;

public class OrderCreatedEvent {

    private Long orderId;
    private String product;
    private Integer quantity;
    private String status;

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(
            Long orderId,
            String product,
            Integer quantity,
            String status) {
        this.orderId = orderId;
        this.product = product;
        this.quantity = quantity;
        this.status = status;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
