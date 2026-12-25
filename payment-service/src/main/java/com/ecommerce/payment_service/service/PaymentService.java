package com.ecommerce.payment_service.service;

import com.ecommerce.payment_service.dto.PaymentRequest;
import com.ecommerce.payment_service.entity.Payment;
import com.ecommerce.payment_service.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {

        var existing = repository.findByOrderId(
                request.orderId()
        );

        if (existing.isPresent()) {

            Payment payment = existing.get();

            if (payment.getAmount()
                    .compareTo(request.amount()) != 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment amount mismatch"
                );
            }

            return payment;
        }

        String status = request.simulateFailure()
                ? "FAILED"
                : "SUCCESS";

        Payment payment = new Payment(
                request.orderId(),
                request.amount(),
                status
        );

        return repository.save(payment);
    }

    public Payment getPayment(Long orderId) {

        return repository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Payment not found"
                        )
                );
    }

    public List<Payment> getSuccessfulPayments() {

    return repository.findByStatus("SUCCESS");
   }
}