package com.ecommerce.inventory_service.controller;

import com.ecommerce.inventory_service.dto.StockRequest;
import com.ecommerce.inventory_service.entity.Inventory;
import com.ecommerce.inventory_service.service.InventoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService
    ) {
        this.inventoryService = inventoryService;
    }

    // Add inventory
    @PostMapping
    public ResponseEntity<Inventory> addInventory(
            @Valid @RequestBody StockRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(inventoryService.addInventory(request));
    }

    // Get all inventory
    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {

        return ResponseEntity.ok(
                inventoryService.getAllInventory()
        );
    }

    // Get inventory by SKU
    @GetMapping("/{skuCode}")
    public ResponseEntity<Inventory> getInventory(
            @PathVariable String skuCode
    ) {

        return ResponseEntity.ok(
                inventoryService.getInventory(skuCode)
        );
    }

    // Check stock availability
    @GetMapping("/check")
    public ResponseEntity<Boolean> checkStock(
            @RequestParam String skuCode,
            @RequestParam int quantity
    ) {

        return ResponseEntity.ok(
                inventoryService.isInStock(skuCode, quantity)
        );
    }

    // Reserve stock
    @PostMapping("/reserve")
    public ResponseEntity<Inventory> reserveStock(
            @Valid @RequestBody StockRequest request
    ) {

        return ResponseEntity.ok(
                inventoryService.reserveStock(request)
        );
    }

    // Release stock
    @PostMapping("/release")
    public ResponseEntity<Inventory> releaseStock(
            @Valid @RequestBody StockRequest request
    ) {

        return ResponseEntity.ok(
                inventoryService.releaseStock(request)
        );
    }
}