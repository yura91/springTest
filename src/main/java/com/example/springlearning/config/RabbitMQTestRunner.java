package com.example.springlearning.config;

import com.example.springlearning.event.OrderCreatedEvent;
import com.example.springlearning.service.OrderEventPublisher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQTestRunner implements CommandLineRunner {

    private final OrderEventPublisher publisher;

    public RabbitMQTestRunner(OrderEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void run(String... args) {

        OrderCreatedEvent event = new OrderCreatedEvent(
                20261222L,
                "Microservices test",
                1,
                "CREATED"
        );

        publisher.publishOrderCreated(event);

        System.out.println("Order event published!");
    }
}
