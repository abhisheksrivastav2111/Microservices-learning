package com.ecommerce.payment_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(

        @NotNull
        @Positive
        Long orderId,

        @NotNull
        @Positive
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        boolean simulateFailure

) {}