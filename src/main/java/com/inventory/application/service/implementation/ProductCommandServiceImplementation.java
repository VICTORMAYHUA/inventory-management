package com.inventory.application.service.implementation;

import com.inventory.application.dto.command.SaveProductCommand;
import com.inventory.application.dto.view.ProductView;
import com.inventory.application.mapper.ProductMapper;
import com.inventory.application.service.ProductCommandService;
import com.inventory.domain.exception.CategoryNotFoundException;
import com.inventory.domain.exception.DuplicateProductSkuException;
import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Category;
import com.inventory.domain.model.Product;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductCommandServiceImplementation implements ProductCommandService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductView createProduct(SaveProductCommand saveProductCommand) {
        String normalizedSku = normalizeSku(saveProductCommand.sku());
        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new DuplicateProductSkuException(normalizedSku);
        }
        Category assignedCategory = findCategoryOrThrow(saveProductCommand.categoryIdentifier());

        Product newProduct = new Product(
                normalizedSku,
                saveProductCommand.name().trim(),
                normalizeDescription(saveProductCommand.description()),
                saveProductCommand.unitPrice(),
                saveProductCommand.stockQuantity(),
                saveProductCommand.minimumStockQuantity(),
                assignedCategory);

        return productMapper.toProductView(productRepository.save(newProduct));
    }

    @Override
    public ProductView updateProduct(Long productIdentifier, SaveProductCommand saveProductCommand) {
        Product existingProduct = productRepository.findWithCategoryById(productIdentifier)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));

        String normalizedSku = normalizeSku(saveProductCommand.sku());
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(normalizedSku, productIdentifier)) {
            throw new DuplicateProductSkuException(normalizedSku);
        }
        Category assignedCategory = findCategoryOrThrow(saveProductCommand.categoryIdentifier());

        existingProduct.changeSku(normalizedSku);
        existingProduct.updateDetails(
                saveProductCommand.name().trim(),
                normalizeDescription(saveProductCommand.description()),
                saveProductCommand.unitPrice(),
                saveProductCommand.minimumStockQuantity(),
                assignedCategory);
        existingProduct.adjustStock(saveProductCommand.stockQuantity());

        return productMapper.toProductView(productRepository.save(existingProduct));
    }

    @Override
    public void deleteProduct(Long productIdentifier) {
        Product existingProduct = productRepository.findById(productIdentifier)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
        productRepository.delete(existingProduct);
    }

    private Category findCategoryOrThrow(Long categoryIdentifier) {
        return categoryRepository.findById(categoryIdentifier)
                .orElseThrow(() -> new CategoryNotFoundException(categoryIdentifier));
    }

    private String normalizeSku(String sku) {
        return sku.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
