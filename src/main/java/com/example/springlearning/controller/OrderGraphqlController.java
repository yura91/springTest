package com.example.springlearning.controller;

import com.example.springlearning.dto.*;
import com.example.springlearning.exception.OrderNotFoundException;
import com.example.springlearning.model.Order;
import com.example.springlearning.repository.OrderRepository;
import com.example.springlearning.service.OrderService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class OrderGraphqlController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderGraphqlController(OrderRepository orderRepository,
                                  OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @QueryMapping
    public Order order(@Argument Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @QueryMapping
    public List<Order> orders() {
        return orderRepository.findAll();
    }

    @MutationMapping
    public OrderResponse createOrder(@Argument CreateOrderInput input) {
        CreateOrderRequest request = new CreateOrderRequest();

        request.setProduct(input.product());
        request.setQuantity(input.quantity());
        request.setCustomerId(input.customerId());

        return orderService.createOrder(request);
    }

    @MutationMapping
    public OrderResponse updateOrderStatus(
            @Argument Long id,
            @Argument UpdateOrderStatusInput input
    ) {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(input.status());

        return orderService.updateOrderStatus(id, request)
                .orElse(null);
    }

    @MutationMapping
    public Boolean deleteOrder(@Argument Long id) {
        orderService.deleteOrder(id);
        return true;
    }
}
