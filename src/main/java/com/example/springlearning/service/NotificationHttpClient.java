package com.example.springlearning.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class NotificationHttpClient {

    private final RestClient restClient;

    public NotificationHttpClient(RestClient notificationRestClient) {
        this.restClient = notificationRestClient;
    }

    public String sendNotification(String message) {
        return restClient.post()
                .uri("/notifications")
                .contentType(MediaType.TEXT_PLAIN)
                .body(message)
                .retrieve()
                .body(String.class);
    }
}
