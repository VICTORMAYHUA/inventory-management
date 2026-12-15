package com.inventory.domain.exception;

/**
 * Base de las excepciones "no encontrado". El manejador global las convierte en una página 404.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
