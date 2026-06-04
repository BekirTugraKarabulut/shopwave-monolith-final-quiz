package com.shopwave.controller;

import com.shopwave.client.InventoryClient;
import com.shopwave.dto.InventoryDto;
import com.shopwave.dto.QuantityRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryClient inventoryClient;

    @GetMapping("/low-stock")
    public List<InventoryDto> lowStock(@RequestParam(defaultValue = "10") int threshold) {
        return inventoryClient.lowStock(threshold);
    }

    @PostMapping("/products/{productId}/add")
    public InventoryDto addStock(@PathVariable Long productId,
            @RequestBody QuantityRequest body) {
        return inventoryClient.addStock(productId, body.getQuantity());
    }

    @GetMapping("/products/{productId}")
    public InventoryDto getByProductId(@PathVariable Long productId) {
        return inventoryClient.getByProductId(productId);
    }
}
