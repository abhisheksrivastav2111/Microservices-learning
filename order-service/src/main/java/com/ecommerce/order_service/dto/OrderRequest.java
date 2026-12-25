package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrderRequest(

        @NotBlank
        String skuCode,

        @Positive
        int quantity,

        @NotNull
        @Positive
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        boolean simulatePaymentFailure

) {}