package com.ecommerce.order_service.dto;

import java.math.BigDecimal;

public record PaymentResponse(

        Long id,

        Long orderId,

        BigDecimal amount,

        String status

) {}