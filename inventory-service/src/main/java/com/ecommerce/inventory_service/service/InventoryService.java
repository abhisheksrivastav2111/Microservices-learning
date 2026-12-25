package com.ecommerce.inventory_service.service;

import com.ecommerce.inventory_service.dto.StockRequest;
import com.ecommerce.inventory_service.entity.Inventory;
import com.ecommerce.inventory_service.repository.InventoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(
            InventoryRepository inventoryRepository
    ) {
        this.inventoryRepository = inventoryRepository;
    }

    // 1. Add a new product
    @Transactional
    public Inventory addInventory(StockRequest request) {

        if (inventoryRepository
                .findBySkuCode(request.skuCode())
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product already exists"
            );
        }

        Inventory inventory = new Inventory(
                request.skuCode(),
                request.quantity()
        );

        return inventoryRepository.save(inventory);
    }

    // 2. Get all products
    @Transactional(readOnly = true)
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // 3. Get a specific product
    @Transactional(readOnly = true)
    public Inventory getInventory(String skuCode) {

        return inventoryRepository
                .findBySkuCode(skuCode)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"
                        )
                );
    }

    // 4. Check stock availability
    @Transactional(readOnly = true)
    public boolean isInStock(
            String skuCode,
            int quantity
    ) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be positive"
            );
        }

        return inventoryRepository
                .findBySkuCode(skuCode)
                .map(inventory ->
                        inventory.getQuantity() >= quantity)
                .orElse(false);
    }

    // 5. Reserve stock
    @Transactional
    public Inventory reserveStock(StockRequest request) {

        Inventory inventory = inventoryRepository
                .findBySkuCodeForUpdate(request.skuCode())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"
                        )
                );

        if (inventory.getQuantity() < request.quantity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock"
            );
        }

        inventory.setQuantity(
                inventory.getQuantity() - request.quantity()
        );

        return inventoryRepository.save(inventory);
    }

    // 6. Release reserved stock
    @Transactional
    public Inventory releaseStock(StockRequest request) {

        Inventory inventory = inventoryRepository
                .findBySkuCodeForUpdate(request.skuCode())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"
                        )
                );

        inventory.setQuantity(
                inventory.getQuantity() + request.quantity()
        );

        return inventoryRepository.save(inventory);
    }
}