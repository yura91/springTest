package com.example.springlearning.controller;

import com.example.springlearning.dto.CreateOrderInput;
import com.example.springlearning.dto.CreateOrderRequest;
import com.example.springlearning.dto.OrderResponse;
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
        return orderRepository.findById(id).orElse(null);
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
}
