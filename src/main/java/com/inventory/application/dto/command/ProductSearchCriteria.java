package com.inventory.application.dto.command;

/**
 * Filtros y paginación del listado de productos.
 */
public record ProductSearchCriteria(
        String searchText,
        Long categoryIdentifier,
        int pageNumber,
        int pageSize
) {

    private static final int MAXIMUM_PAGE_SIZE = 100;

    public ProductSearchCriteria {
        searchText = searchText == null ? "" : searchText.trim();
        pageNumber = Math.max(pageNumber, 0);
        pageSize = Math.clamp(pageSize, 1, MAXIMUM_PAGE_SIZE);
    }

    public boolean hasCategoryFilter() {
        return categoryIdentifier != null;
    }
}
