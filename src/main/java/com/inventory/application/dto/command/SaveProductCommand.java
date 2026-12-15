package com.inventory.application.dto.command;

import java.math.BigDecimal;

/**
 * Datos para crear o actualizar un producto. Es independiente del formulario web.
 */
public record SaveProductCommand(
        String sku,
        String name,
        String description,
        BigDecimal unitPrice,
        Integer stockQuantity,
        Integer minimumStockQuantity,
        Long categoryIdentifier
) {
}
