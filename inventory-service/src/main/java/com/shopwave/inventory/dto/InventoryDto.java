package com.shopwave.inventory.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventoryDto {

    private Long id;
    private Long productId;
    private int quantity;
    private int reserved;
    private int availableQuantity;
    private OffsetDateTime updatedAt;
}
