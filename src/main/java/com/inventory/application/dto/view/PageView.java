package com.inventory.application.dto.view;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Página de resultados lista para la vista, con ayudas para dibujar la paginación.
 */
public record PageView<ContentType>(
        List<ContentType> content,
        int currentPageNumber,
        int pageSize,
        int totalPages,
        long totalElements
) {

    public static <EntityType, ContentType> PageView<ContentType> fromPage(Page<EntityType> entityPage,
                                                                         Function<EntityType, ContentType> contentMapper) {
        return new PageView<>(
                entityPage.getContent().stream().map(contentMapper).toList(),
                entityPage.getNumber(),
                entityPage.getSize(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements());
    }

    public boolean hasPreviousPage() {
        return currentPageNumber > 0;
    }

    public boolean hasNextPage() {
        return currentPageNumber + 1 < totalPages;
    }

    public boolean isEmpty() {
        return content.isEmpty();
    }
}
