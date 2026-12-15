package com.inventory.domain.exception;

/**
 * Base de las excepciones por reglas de negocio. El controlador las muestra como mensaje en el formulario.
 */
public abstract class BusinessRuleViolationException extends RuntimeException {

    protected BusinessRuleViolationException(String message) {
        super(message);
    }
}
