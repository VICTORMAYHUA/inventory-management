package com.inventory.application.service;

import com.inventory.application.dto.command.SaveProductCommand;
import com.inventory.application.dto.view.ProductView;

/**
 * Operaciones que modifican productos.
 */
public interface ProductCommandService {

    ProductView createProduct(SaveProductCommand saveProductCommand);

    ProductView updateProduct(Long productIdentifier, SaveProductCommand saveProductCommand);

    void deleteProduct(Long productIdentifier);
}
