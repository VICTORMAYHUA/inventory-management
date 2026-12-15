package com.inventory.domain.exception;

public class DuplicateCategoryNameException extends BusinessRuleViolationException {

    public DuplicateCategoryNameException(String categoryName) {
        super("Ya existe una categoría llamada \"" + categoryName + "\"");
    }
}
