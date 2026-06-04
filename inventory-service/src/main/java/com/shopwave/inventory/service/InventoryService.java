package com.shopwave.inventory.service;

import com.shopwave.inventory.domain.Inventory;
import com.shopwave.inventory.dto.InventoryDto;
import com.shopwave.inventory.exception.InsufficientStockException;
import com.shopwave.inventory.exception.NotFoundException;
import com.shopwave.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public InventoryDto getByProductId(Long productId) {
        return toDto(inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new NotFoundException("Inventory not found for product: " + productId)));
    }

    @Transactional(readOnly = true)
    public List<InventoryDto> getLowStock(int threshold) {
        return inventoryRepository.findLowStock(threshold).stream().map(this::toDto).toList();
    }

    @Transactional
    public InventoryDto addStock(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdWithLock(productId)
                .orElseGet(() -> Inventory.builder().productId(productId).quantity(0).reserved(0).build());
        inv.setQuantity(inv.getQuantity() + quantity);
        inventoryRepository.save(inv);
        log.info("Stock added productId={} qty={} total={}", productId, quantity, inv.getQuantity());
        return toDto(inv);
    }

    @Transactional
    public InventoryDto reserve(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new NotFoundException("Inventory not found: " + productId));

        if (!inv.canReserve(quantity)) {
            throw new InsufficientStockException(productId, inv.availableQuantity(), quantity);
        }

        inv.reserve(quantity);
        inventoryRepository.save(inv);
        log.info("Stock reserved productId={} qty={} available={}", productId, quantity, inv.availableQuantity());
        return toDto(inv);
    }

    @Transactional
    public InventoryDto release(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new NotFoundException("Inventory not found: " + productId));
        inv.release(quantity);
        inventoryRepository.save(inv);
        log.info("Stock released productId={} qty={}", productId, quantity);
        return toDto(inv);
    }

    @Transactional
    public InventoryDto deduct(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new NotFoundException("Inventory not found: " + productId));
        inv.deduct(quantity);
        inventoryRepository.save(inv);
        log.info("Stock deducted productId={} qty={} available={}", productId, quantity, inv.availableQuantity());
        return toDto(inv);
    }

    private InventoryDto toDto(Inventory inv) {
        return InventoryDto.builder()
                .id(inv.getId())
                .productId(inv.getProductId())
                .quantity(inv.getQuantity())
                .reserved(inv.getReserved())
                .availableQuantity(inv.availableQuantity())
                .updatedAt(inv.getUpdatedAt())
                .build();
    }
}
