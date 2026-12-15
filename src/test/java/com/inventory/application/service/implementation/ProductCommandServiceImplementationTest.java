package com.inventory.application.service.implementation;

import com.inventory.application.dto.command.SaveProductCommand;
import com.inventory.application.dto.view.ProductView;
import com.inventory.application.mapper.ProductMapper;
import com.inventory.domain.exception.CategoryNotFoundException;
import com.inventory.domain.exception.DuplicateProductSkuException;
import com.inventory.domain.exception.InvalidStockOperationException;
import com.inventory.domain.model.Category;
import com.inventory.domain.model.Product;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductCommandServiceImplementationTest {

    private static final Long EXISTING_CATEGORY_IDENTIFIER = 3L;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private ProductCommandServiceImplementation productCommandService;

    @BeforeEach
    void setUpProductCommandService() {
        productCommandService = new ProductCommandServiceImplementation(
                productRepository, categoryRepository, new ProductMapper());
    }

    @Test
    void shouldCreateProductWithNormalizedSku() {
        Category computingCategory = new Category("Computación", null);
        when(productRepository.existsBySkuIgnoreCase("LAP-001")).thenReturn(false);
        when(categoryRepository.findById(EXISTING_CATEGORY_IDENTIFIER)).thenReturn(Optional.of(computingCategory));
        when(productRepository.save(any(Product.class))).thenAnswer(saveInvocation -> saveInvocation.getArgument(0));

        ProductView createdProduct = productCommandService.createProduct(buildSaveProductCommand("  lap-001 ", 10));

        assertThat(createdProduct.sku()).isEqualTo("LAP-001");
        assertThat(createdProduct.categoryName()).isEqualTo("Computación");
        assertThat(createdProduct.inventoryValue()).isEqualByComparingTo("1000.00");
    }

    @Test
    void shouldRejectProductWhenSkuAlreadyExists() {
        when(productRepository.existsBySkuIgnoreCase("LAP-001")).thenReturn(true);

        assertThatThrownBy(() -> productCommandService.createProduct(buildSaveProductCommand("LAP-001", 10)))
                .isInstanceOf(DuplicateProductSkuException.class);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldRejectProductWhenCategoryDoesNotExist() {
        when(productRepository.existsBySkuIgnoreCase("LAP-001")).thenReturn(false);
        when(categoryRepository.findById(EXISTING_CATEGORY_IDENTIFIER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productCommandService.createProduct(buildSaveProductCommand("LAP-001", 10)))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void shouldRejectNegativeStockAtDomainLevel() {
        Category computingCategory = new Category("Computación", null);

        assertThatThrownBy(() -> new Product("LAP-002", "Laptop", null, new BigDecimal("100.00"), -1, 2, computingCategory))
                .isInstanceOf(InvalidStockOperationException.class);
    }

    @Test
    void shouldMarkProductBelowMinimumStock() {
        Category computingCategory = new Category("Computación", null);
        Product scarceProduct = new Product("MON-027", "Monitor", null, new BigDecimal("899.00"), 3, 4, computingCategory);

        assertThat(scarceProduct.isBelowMinimumStock()).isTrue();
    }

    private SaveProductCommand buildSaveProductCommand(String sku, int stockQuantity) {
        return new SaveProductCommand(sku, "Laptop 14 pulgadas", "16 GB RAM",
                new BigDecimal("100.00"), stockQuantity, 2, EXISTING_CATEGORY_IDENTIFIER);
    }
}
