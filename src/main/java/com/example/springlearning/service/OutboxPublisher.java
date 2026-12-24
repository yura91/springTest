package com.example.springlearning.service;

import com.example.springlearning.event.OrderCreatedEvent;
import com.example.springlearning.event.OutboxEvent;
import com.example.springlearning.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            OrderEventPublisher orderEventPublisher,
            ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.orderEventPublisher = orderEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> events =
                outboxRepository.findByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxEvent event : events) {

            try {
                OrderCreatedEvent orderEvent = objectMapper.readValue(
                        event.getPayload(),
                        OrderCreatedEvent.class
                );

                orderEventPublisher.publishOrderCreated(orderEvent);

                event.setStatus("PUBLISHED");
                outboxRepository.save(event);

            } catch (Exception e) {
                System.err.println(
                        "Failed to publish outbox event ID: " + event.getId()
                );
                e.printStackTrace();
            }
        }

    }
}
