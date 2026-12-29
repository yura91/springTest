package com.example.springlearning.controller;

import com.example.springlearning.model.Order;
import com.example.springlearning.repository.OrderRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class OrderGraphqlController {

    private final OrderRepository orderRepository;

    public OrderGraphqlController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryMapping
    public Order order(@Argument Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Order> orders() {
        return orderRepository.findAll();
    }
}
