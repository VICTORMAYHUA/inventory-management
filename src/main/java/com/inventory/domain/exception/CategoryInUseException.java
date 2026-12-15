package com.inventory.domain.exception;

public class CategoryInUseException extends BusinessRuleViolationException {

    public CategoryInUseException(String categoryName, long assignedProductCount) {
        super("No se puede eliminar la categoría \"" + categoryName + "\" porque tiene "
                + assignedProductCount + " producto(s) asignado(s)");
    }
}
