package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.InventoryClient;
import com.ecommerce.order_service.client.PaymentClient;
import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;

    public OrderService(
            OrderRepository repository,
            InventoryClient inventoryClient,
            PaymentClient paymentClient
    ) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
        this.paymentClient = paymentClient;
    }

    public Order placeOrder(OrderRequest request) {

        // STEP 1: Create order
        Order order = new Order(
                request.skuCode(),
                request.quantity(),
                request.amount(),
                "PENDING"
        );

        order = repository.save(order);

        StockRequest stockRequest = new StockRequest(
                request.skuCode(),
                request.quantity()
        );

        // STEP 2: Reserve inventory
        try {

            inventoryClient.reserveStock(stockRequest);

        } catch (HttpClientErrorException ex) {

            int status = ex.getStatusCode().value();

            if (status == 404 || status == 409) {
                return updateStatus(order, "REJECTED");
            }

            return updateStatus(
                    order, "RESERVATION_UNKNOWN"
            );

        } catch (RestClientException ex) {

            return updateStatus(
                    order, "RESERVATION_UNKNOWN"
            );
        }

        updateStatus(order, "STOCK_RESERVED");

        // STEP 3: Process payment
        PaymentResponse payment;

        try {

            payment = paymentClient.processPayment(
                    new PaymentRequest(
                            order.getId(),
                            request.amount(),
                            request.simulatePaymentFailure()
                    )
            );

        } catch (RestClientException ex) {

            return updateStatus(
                    order, "PAYMENT_UNKNOWN"
            );
        }

        // STEP 4: Confirm successful payment
        if (payment != null &&
                "SUCCESS".equals(payment.status())) {

            return updateStatus(order, "CONFIRMED");
        }

        // STEP 5: Handle confirmed payment failure
        if (payment != null &&
                "FAILED".equals(payment.status())) {

            updateStatus(order, "COMPENSATION_PENDING");

            try {

                inventoryClient.releaseStock(
                        stockRequest
                );

                return updateStatus(order, "CANCELLED");

            } catch (RestClientException ex) {

                return updateStatus(
                        order, "COMPENSATION_REQUIRED"
                );
            }
        }

        return updateStatus(order, "PAYMENT_UNKNOWN");
    }

    private Order updateStatus(
            Order order,
            String status
    ) {

        order.setStatus(status);

        return repository.save(order);
    }

    public Order getOrder(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }
}