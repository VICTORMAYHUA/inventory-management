package com.inventory.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Usuarios y datos de ejemplo que se crean al arrancar. Las contraseñas llegan por variables de entorno.
 */
@ConfigurationProperties(prefix = "application.initial-data")
public record InitialDataProperties(
        String administratorUsername,
        String administratorPassword,
        String viewerUsername,
        String viewerPassword,
        boolean loadSampleInventory
) {
}
