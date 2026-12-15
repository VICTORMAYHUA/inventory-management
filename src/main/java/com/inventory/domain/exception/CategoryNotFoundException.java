package com.inventory.domain.exception;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(Long categoryIdentifier) {
        super("No existe la categoría con identificador " + categoryIdentifier);
    }
}
