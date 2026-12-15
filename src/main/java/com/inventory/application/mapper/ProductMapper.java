package com.inventory.application.mapper;

import com.inventory.application.dto.view.ProductView;
import com.inventory.domain.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductView toProductView(Product product) {
        return new ProductView(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getUnitPrice(),
                product.getStockQuantity(),
                product.getMinimumStockQuantity(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.isBelowMinimumStock(),
                product.calculateInventoryValue(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
