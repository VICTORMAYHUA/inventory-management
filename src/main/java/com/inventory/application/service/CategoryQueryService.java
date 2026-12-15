package com.inventory.application.service;

import com.inventory.application.dto.view.CategoryView;

import java.util.List;

/**
 * Consultas de categorías (solo lectura).
 */
public interface CategoryQueryService {

    List<CategoryView> findAllCategories();

    CategoryView findCategoryById(Long categoryIdentifier);
}
