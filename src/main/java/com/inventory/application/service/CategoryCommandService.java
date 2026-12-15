package com.inventory.application.service;

import com.inventory.application.dto.command.SaveCategoryCommand;
import com.inventory.application.dto.view.CategoryView;

/**
 * Operaciones que modifican categorías.
 */
public interface CategoryCommandService {

    CategoryView createCategory(SaveCategoryCommand saveCategoryCommand);

    CategoryView updateCategory(Long categoryIdentifier, SaveCategoryCommand saveCategoryCommand);

    void deleteCategory(Long categoryIdentifier);
}
