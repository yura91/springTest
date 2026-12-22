package com.example.springlearning.service;

import com.example.springlearning.event.OrderCreatedEvent;
import com.example.springlearning.model.ProcessedOrderEvent;
import com.example.springlearning.repository.ProcessedOrderEventRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {
    private final ProcessedOrderEventRepository processedOrderEventRepository;

    public OrderEventConsumer(
            ProcessedOrderEventRepository processedOrderEventRepository) {
        this.processedOrderEventRepository = processedOrderEventRepository;
    }

    @RabbitListener(queues = "order.created.queue")
    public void handleOrderCreated(
            OrderCreatedEvent event,
            com.rabbitmq.client.Channel channel,
            @org.springframework.messaging.handler.annotation.Header(
                    org.springframework.amqp.support.AmqpHeaders.DELIVERY_TAG
            ) long deliveryTag
    ) throws java.io.IOException {

        // 1. Проверяем, обрабатывался ли заказ ранее
        if (processedOrderEventRepository.existsById(event.getOrderId())) {

            System.out.println(
                    "Order " + event.getOrderId() + " already processed. Skipping."
            );

            channel.basicAck(deliveryTag, false);
            return;
        }

        // Временный тест DLQ
        if (Long.valueOf(987654321L).equals(event.getOrderId())) {

            System.out.println("Rejecting test message...");

            channel.basicNack(deliveryTag, false, false);

            System.out.println("Message rejected!");

            return;
        }

        // 2. Обрабатываем новый заказ
        System.out.println("Received order event!");

        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Product: " + event.getProduct());
        System.out.println("Quantity: " + event.getQuantity());
        System.out.println("Status: " + event.getStatus());

        // 3. Сохраняем информацию об обработанном заказе
        processedOrderEventRepository.save(
                new ProcessedOrderEvent(event.getOrderId())
        );

        // 4. Подтверждаем обработку
        channel.basicAck(deliveryTag, false);

        System.out.println("Message acknowledged!");
    }
}
