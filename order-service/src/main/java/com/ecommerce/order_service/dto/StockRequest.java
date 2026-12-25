package com.ecommerce.order_service.dto;

public record StockRequest(

        String skuCode,

        int quantity

) {}