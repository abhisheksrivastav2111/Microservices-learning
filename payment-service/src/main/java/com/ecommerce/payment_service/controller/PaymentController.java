package com.ecommerce.payment_service.controller;

import com.ecommerce.payment_service.dto.PaymentRequest;
import com.ecommerce.payment_service.entity.Payment;
import com.ecommerce.payment_service.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public Payment processPayment(
            @Valid @RequestBody PaymentRequest request
    ) {
        return service.processPayment(request);
    }

    @GetMapping("/{orderId}")
    public Payment getPayment(
            @PathVariable("orderId") Long orderId
    ) {
        return service.getPayment(orderId);
    }
    @GetMapping("/successful")
public List<Payment> getSuccessfulPayments() {

    return service.getSuccessfulPayments();
}
}