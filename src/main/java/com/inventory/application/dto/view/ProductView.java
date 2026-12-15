package com.inventory.application.dto.view;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos del producto preparados para mostrarse en las vistas (la entidad nunca llega a la plantilla).
 */
public record ProductView(
        Long productIdentifier,
        String sku,
        String name,
        String description,
        BigDecimal unitPrice,
        Integer stockQuantity,
        Integer minimumStockQuantity,
        Long categoryIdentifier,
        String categoryName,
        boolean belowMinimumStock,
        BigDecimal inventoryValue,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
