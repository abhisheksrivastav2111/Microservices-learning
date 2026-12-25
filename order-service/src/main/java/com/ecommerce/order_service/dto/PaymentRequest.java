package com.ecommerce.order_service.dto;

import java.math.BigDecimal;

public record PaymentRequest(

        Long orderId,

        BigDecimal amount,

        boolean simulateFailure

) {}