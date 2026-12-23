package com.example.springlearning.service;

import com.example.springlearning.event.NotificationSentEvent;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class NotificationSentConsumer {

    private final ObjectMapper objectMapper;

    public NotificationSentConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "notification.sent.queue")
    public void handleNotificationSent(Message message) throws IOException {

        NotificationSentEvent event = objectMapper.readValue(
                message.getBody(),
                NotificationSentEvent.class
        );

        System.out.println("================================");
        System.out.println("NOTIFICATION CONFIRMATION RECEIVED!");
        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Message: " + event.getMessage());
        System.out.println("================================");
    }
}
