package com.inventory.application.mapper;

import com.inventory.application.dto.command.SaveCategoryCommand;
import com.inventory.application.dto.view.CategoryView;
import com.inventory.domain.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toNewCategory(SaveCategoryCommand saveCategoryCommand) {
        return new Category(saveCategoryCommand.name().trim(), normalizeDescription(saveCategoryCommand.description()));
    }

    public CategoryView toCategoryView(Category category, long productCount) {
        return new CategoryView(category.getId(), category.getName(), category.getDescription(), productCount);
    }

    public String normalizeDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }
}
