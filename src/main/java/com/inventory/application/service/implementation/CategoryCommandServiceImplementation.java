package com.inventory.application.service.implementation;

import com.inventory.application.dto.command.SaveCategoryCommand;
import com.inventory.application.dto.view.CategoryView;
import com.inventory.application.mapper.CategoryMapper;
import com.inventory.application.service.CategoryCommandService;
import com.inventory.domain.exception.CategoryInUseException;
import com.inventory.domain.exception.CategoryNotFoundException;
import com.inventory.domain.exception.DuplicateCategoryNameException;
import com.inventory.domain.model.Category;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryCommandServiceImplementation implements CategoryCommandService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryView createCategory(SaveCategoryCommand saveCategoryCommand) {
        String categoryName = saveCategoryCommand.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new DuplicateCategoryNameException(categoryName);
        }
        Category savedCategory = categoryRepository.save(categoryMapper.toNewCategory(saveCategoryCommand));
        return categoryMapper.toCategoryView(savedCategory, 0);
    }

    @Override
    public CategoryView updateCategory(Long categoryIdentifier, SaveCategoryCommand saveCategoryCommand) {
        Category existingCategory = findCategoryOrThrow(categoryIdentifier);
        String categoryName = saveCategoryCommand.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryName, categoryIdentifier)) {
            throw new DuplicateCategoryNameException(categoryName);
        }
        existingCategory.rename(categoryName, categoryMapper.normalizeDescription(saveCategoryCommand.description()));
        return categoryMapper.toCategoryView(existingCategory, productRepository.countByCategoryId(categoryIdentifier));
    }

    @Override
    public void deleteCategory(Long categoryIdentifier) {
        Category existingCategory = findCategoryOrThrow(categoryIdentifier);
        long assignedProductCount = productRepository.countByCategoryId(categoryIdentifier);
        if (assignedProductCount > 0) {
            throw new CategoryInUseException(existingCategory.getName(), assignedProductCount);
        }
        categoryRepository.delete(existingCategory);
    }

    private Category findCategoryOrThrow(Long categoryIdentifier) {
        return categoryRepository.findById(categoryIdentifier)
                .orElseThrow(() -> new CategoryNotFoundException(categoryIdentifier));
    }
}
