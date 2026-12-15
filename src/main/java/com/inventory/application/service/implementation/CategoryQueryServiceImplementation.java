package com.inventory.application.service.implementation;

import com.inventory.application.dto.view.CategoryView;
import com.inventory.application.mapper.CategoryMapper;
import com.inventory.application.service.CategoryQueryService;
import com.inventory.domain.exception.CategoryNotFoundException;
import com.inventory.domain.model.Category;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryQueryServiceImplementation implements CategoryQueryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryView> findAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toCategoryViewWithProductCount)
                .toList();
    }

    @Override
    public CategoryView findCategoryById(Long categoryIdentifier) {
        return categoryRepository.findById(categoryIdentifier)
                .map(this::toCategoryViewWithProductCount)
                .orElseThrow(() -> new CategoryNotFoundException(categoryIdentifier));
    }

    private CategoryView toCategoryViewWithProductCount(Category category) {
        return categoryMapper.toCategoryView(category, productRepository.countByCategoryId(category.getId()));
    }
}
