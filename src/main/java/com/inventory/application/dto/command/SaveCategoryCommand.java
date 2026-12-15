package com.inventory.application.dto.command;

/**
 * Datos para crear o actualizar una categoría. Es independiente del formulario web.
 */
public record SaveCategoryCommand(String name, String description) {
}
