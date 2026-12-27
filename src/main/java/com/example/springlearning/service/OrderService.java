package com.example.springlearning.service;

import com.example.springlearning.dto.CreateOrderRequest;
import com.example.springlearning.dto.OrderResponse;
import com.example.springlearning.dto.UpdateOrderRequest;
import com.example.springlearning.dto.UpdateOrderStatusRequest;
import com.example.springlearning.event.OrderCreatedEvent;
import com.example.springlearning.event.OutboxEvent;
import com.example.springlearning.model.Customer;
import com.example.springlearning.model.Order;
import com.example.springlearning.repository.CustomerRepository;
import com.example.springlearning.repository.OrderRepository;
import com.example.springlearning.repository.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final KafkaOrderEventPublisher kafkaOrderEventPublisher;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        OrderEventPublisher orderEventPublisher,
                        OutboxRepository outboxRepository,
                        KafkaOrderEventPublisher kafkaOrderEventPublisher,
                        ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.orderEventPublisher = orderEventPublisher;
        this.outboxRepository = outboxRepository;
        this.kafkaOrderEventPublisher = kafkaOrderEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow();

        Order order = new Order(
                request.getProduct(),
                request.getQuantity(),
                "CREATED"
        );

        order.setCustomer(customer);

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getProduct(),
                savedOrder.getQuantity(),
                savedOrder.getStatus()
        );

        kafkaOrderEventPublisher.publishOrderCreated(event);

        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent(
                    "Order",
                    savedOrder.getId(),
                    "ORDER_CREATED",
                    payload,
                    "PENDING"
            );

            outboxRepository.save(outboxEvent);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize order event", e);
        }

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getProduct(),
                savedOrder.getQuantity(),
                savedOrder.getStatus()
        );
    }

    @Transactional
    public void testCascade() {

        Customer customer = new Customer("Cascade Test");

        Order order = new Order(
                "MacBook",
                1,
                "CREATED"
        );

        customer.addOrder(order);

        customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Optional<OrderResponse> getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getProduct(),
                        order.getQuantity(),
                        order.getStatus()
                ));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getProduct(),
                        order.getQuantity(),
                        order.getStatus()
                ))
                .toList();
    }

    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    @Transactional
    public Optional<OrderResponse> updateOrder(
            Long id,
            UpdateOrderRequest request) {

        return orderRepository.findById(id)
                .map(order -> {
                    order.setProduct(request.getProduct());
                    order.setQuantity(request.getQuantity());

                    Order updatedOrder = orderRepository.save(order);

                    return new OrderResponse(
                            updatedOrder.getId(),
                            updatedOrder.getProduct(),
                            updatedOrder.getQuantity(),
                            updatedOrder.getStatus()
                    );
                });
    }

    @Transactional
    public Optional<OrderResponse> updateOrderStatus(
            Long id,
            UpdateOrderStatusRequest request) {

        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(request.getStatus());

                    return new OrderResponse(
                            order.getId(),
                            order.getProduct(),
                            order.getQuantity(),
                            order.getStatus());
                });
    }
}

