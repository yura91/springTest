package com.example.springlearning;

import com.example.springlearning.event.OrderCreatedEvent;
import com.example.springlearning.service.OrderEventPublisher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQTestRunner implements CommandLineRunner {

    private final OrderEventPublisher orderEventPublisher;

    public RabbitMQTestRunner(OrderEventPublisher orderEventPublisher) {
        this.orderEventPublisher = orderEventPublisher;
    }

    @Override
    public void run(String... args) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                102L,
                "MacBook Air",
                1,
                "CREATED"
        );

        orderEventPublisher.publishOrderCreated(event);

        System.out.println("Order event published!");
    }
}
