package com.inventory.domain.model;

import com.inventory.domain.exception.InvalidStockOperationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Producto del inventario. Las reglas sobre el stock viven dentro de la entidad.
 */
@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código único de inventario (Stock Keeping Unit). */
    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Column(name = "minimum_stock_quantity", nullable = false)
    private Integer minimumStockQuantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Product(String sku, String name, String description, BigDecimal unitPrice,
                   Integer stockQuantity, Integer minimumStockQuantity, Category category) {
        this.sku = sku;
        updateDetails(name, description, unitPrice, minimumStockQuantity, category);
        this.stockQuantity = requireNonNegative(stockQuantity);
    }

    public void updateDetails(String newName, String newDescription, BigDecimal newUnitPrice,
                              Integer newMinimumStockQuantity, Category newCategory) {
        this.name = newName;
        this.description = newDescription;
        this.unitPrice = newUnitPrice;
        this.minimumStockQuantity = requireNonNegative(newMinimumStockQuantity);
        this.category = newCategory;
    }

    public void changeSku(String newSku) {
        this.sku = newSku;
    }

    public void adjustStock(Integer newStockQuantity) {
        this.stockQuantity = requireNonNegative(newStockQuantity);
    }

    public boolean isBelowMinimumStock() {
        return stockQuantity <= minimumStockQuantity;
    }

    public BigDecimal calculateInventoryValue() {
        return unitPrice.multiply(BigDecimal.valueOf(stockQuantity));
    }

    private Integer requireNonNegative(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new InvalidStockOperationException("La cantidad de stock no puede ser negativa");
        }
        return quantity;
    }

    @PrePersist
    protected void assignCreationDates() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        this.createdAt = currentDateTime;
        this.updatedAt = currentDateTime;
    }

    @PreUpdate
    protected void assignUpdateDate() {
        this.updatedAt = LocalDateTime.now();
    }
}
