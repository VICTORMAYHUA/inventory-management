package com.inventory.presentation.form;

import com.inventory.application.dto.command.SaveProductCommand;
import com.inventory.application.dto.view.ProductView;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Objeto que se enlaza con el formulario HTML de productos y concentra sus validaciones.
 */
@Getter
@Setter
@NoArgsConstructor
public class ProductForm {

    @NotBlank(message = "El código SKU es obligatorio")
    @Size(max = 30, message = "El código SKU no puede superar los 30 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "El código SKU solo admite letras, números y guiones")
    private String sku;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    private String description;

    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor que cero")
    @Digits(integer = 10, fraction = 2, message = "El precio admite como máximo 2 decimales")
    private BigDecimal unitPrice;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stockQuantity;

    @NotNull(message = "El stock mínimo es obligatorio")
    @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
    private Integer minimumStockQuantity;

    @NotNull(message = "Seleccione una categoría")
    private Long categoryIdentifier;

    public static ProductForm fromView(ProductView productView) {
        ProductForm productForm = new ProductForm();
        productForm.setSku(productView.sku());
        productForm.setName(productView.name());
        productForm.setDescription(productView.description());
        productForm.setUnitPrice(productView.unitPrice());
        productForm.setStockQuantity(productView.stockQuantity());
        productForm.setMinimumStockQuantity(productView.minimumStockQuantity());
        productForm.setCategoryIdentifier(productView.categoryIdentifier());
        return productForm;
    }

    public SaveProductCommand toCommand() {
        return new SaveProductCommand(sku, name, description, unitPrice,
                stockQuantity, minimumStockQuantity, categoryIdentifier);
    }
}
