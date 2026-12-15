package com.inventory.application.service;

import com.inventory.application.dto.command.ProductSearchCriteria;
import com.inventory.application.dto.view.PageView;
import com.inventory.application.dto.view.ProductView;

/**
 * Consultas de productos (solo lectura).
 */
public interface ProductQueryService {

    PageView<ProductView> searchProducts(ProductSearchCriteria productSearchCriteria);

    ProductView findProductById(Long productIdentifier);
}
