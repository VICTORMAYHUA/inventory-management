package com.inventory.domain.exception;

public class InvalidStockOperationException extends BusinessRuleViolationException {

    public InvalidStockOperationException(String message) {
        super(message);
    }
}
