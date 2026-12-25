package com.ecommerce.inventory_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record StockRequest(

        @NotBlank
        String skuCode,

        @Positive
        int quantity

) {
}