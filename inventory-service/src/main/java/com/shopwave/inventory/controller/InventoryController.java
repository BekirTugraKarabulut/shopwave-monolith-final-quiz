package com.shopwave.inventory.controller;

import com.shopwave.inventory.dto.InventoryDto;
import com.shopwave.inventory.dto.QuantityRequest;
import com.shopwave.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/products/{productId}")
    public InventoryDto getByProductId(@PathVariable Long productId) {
        return inventoryService.getByProductId(productId);
    }

    @GetMapping("/low-stock")
    public List<InventoryDto> lowStock(@RequestParam(defaultValue = "10") int threshold) {
        return inventoryService.getLowStock(threshold);
    }

    @PostMapping("/products/{productId}/stock")
    public InventoryDto addStock(@PathVariable Long productId, @Valid @RequestBody QuantityRequest body) {
        return inventoryService.addStock(productId, body.getQuantity());
    }

    @PostMapping("/products/{productId}/reserve")
    public InventoryDto reserve(@PathVariable Long productId, @Valid @RequestBody QuantityRequest body) {
        return inventoryService.reserve(productId, body.getQuantity());
    }

    @PostMapping("/products/{productId}/release")
    public InventoryDto release(@PathVariable Long productId, @Valid @RequestBody QuantityRequest body) {
        return inventoryService.release(productId, body.getQuantity());
    }

    @PostMapping("/products/{productId}/deduct")
    public InventoryDto deduct(@PathVariable Long productId, @Valid @RequestBody QuantityRequest body) {
        return inventoryService.deduct(productId, body.getQuantity());
    }
}
