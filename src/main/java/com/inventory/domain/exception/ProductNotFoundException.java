package com.inventory.domain.exception;

public class ProductNotFoundException extends ResourceNotFoundException {

    public ProductNotFoundException(Long productIdentifier) {
        super("No existe el producto con identificador " + productIdentifier);
    }
}
