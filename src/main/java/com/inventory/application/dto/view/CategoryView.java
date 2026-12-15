package com.inventory.application.dto.view;

public record CategoryView(
        Long categoryIdentifier,
        String name,
        String description,
        long productCount
) {
}
