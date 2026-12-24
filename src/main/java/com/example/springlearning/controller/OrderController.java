package com.example.springlearning.controller;


import com.example.springlearning.dto.CreateOrderRequest;
import com.example.springlearning.dto.OrderResponse;
import com.example.springlearning.dto.UpdateOrderRequest;
import com.example.springlearning.dto.UpdateOrderStatusRequest;
import com.example.springlearning.service.NotificationHttpClient;
import com.example.springlearning.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final NotificationHttpClient notificationHttpClient;

    public OrderController(OrderService orderService, NotificationHttpClient notificationHttpClient) {
        this.orderService = orderService;
        this.notificationHttpClient = notificationHttpClient;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/notification-confirmation")
    public ResponseEntity<String> notificationConfirmation(
            @RequestBody String message
    ) {
        System.out.println("================================");
        System.out.println("HTTP CONFIRMATION RECEIVED!");
        System.out.println("Message: " + message);
        System.out.println("================================");

        return ResponseEntity.ok("Confirmation received by Order Service");
    }

    @PostMapping("/test-cascade")
    public ResponseEntity<Void> testCascade() {
        orderService.testCascade();
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderRequest request) {

        return orderService.updateOrder(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id) {

        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return orderService.updateOrderStatus(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/http-notification-test")
    public ResponseEntity<String> testHttpNotification(
            @RequestBody String message
    ) {
        String response = notificationHttpClient.sendNotification(message);
        return ResponseEntity.ok(response);
    }
}