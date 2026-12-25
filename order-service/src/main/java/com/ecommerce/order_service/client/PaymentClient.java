package com.ecommerce.order_service.client;

import com.ecommerce.order_service.dto.PaymentRequest;
import com.ecommerce.order_service.dto.PaymentResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(
            RestClient.Builder builder,
            @Value("${services.payment.url}") String url
    ) {

        this.restClient = builder.clone()
                .baseUrl(url)
                .build();
    }

    public PaymentResponse processPayment(
            PaymentRequest request
    ) {

        return restClient.post()
                .uri("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public PaymentResponse getPayment(Long orderId) {

        return restClient.get()
                .uri("/api/payments/{orderId}", orderId)
                .retrieve()
                .body(PaymentResponse.class);
    }
}