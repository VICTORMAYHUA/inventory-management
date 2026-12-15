package com.inventory.domain.exception;

public class DuplicateProductSkuException extends BusinessRuleViolationException {

    public DuplicateProductSkuException(String productSku) {
        super("Ya existe un producto con el código SKU \"" + productSku + "\"");
    }
}
