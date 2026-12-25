package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public Order placeOrder(
            @Valid @RequestBody OrderRequest request
    ) {

        return service.placeOrder(request);
    }

    @GetMapping("/{id}")
    public Order getOrder(
            @PathVariable("id") Long id
    ) {

        return service.getOrder(id);
    }

    @GetMapping
    public List<Order> getAllOrders() {

        return service.getAllOrders();
    }
}