package com.inventory.presentation.controller;

/**
 * Nombres de los atributos flash que muestran mensajes después de una redirección (patrón Post/Redirect/Get).
 */
public final class FlashMessageAttributes {

    public static final String SUCCESS_MESSAGE = "successMessage";
    public static final String ERROR_MESSAGE = "errorMessage";

    private FlashMessageAttributes() {
        throw new UnsupportedOperationException("Clase de constantes: no debe instanciarse");
    }
}
