package com.inventory.application.service.implementation;

import com.inventory.application.dto.command.SaveCategoryCommand;
import com.inventory.application.dto.view.CategoryView;
import com.inventory.application.mapper.CategoryMapper;
import com.inventory.domain.exception.CategoryInUseException;
import com.inventory.domain.exception.DuplicateCategoryNameException;
import com.inventory.domain.model.Category;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryCommandServiceImplementationTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    private CategoryCommandServiceImplementation categoryCommandService;

    @BeforeEach
    void setUpCategoryCommandService() {
        categoryCommandService = new CategoryCommandServiceImplementation(
                categoryRepository, productRepository, new CategoryMapper());
    }

    @Test
    void shouldCreateCategoryWithTrimmedNameAndEmptyDescriptionAsNull() {
        when(categoryRepository.existsByNameIgnoreCase("Computación")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(saveInvocation -> saveInvocation.getArgument(0));

        CategoryView createdCategory = categoryCommandService.createCategory(new SaveCategoryCommand("  Computación ", "   "));

        assertThat(createdCategory.name()).isEqualTo("Computación");
        assertThat(createdCategory.description()).isNull();
    }

    @Test
    void shouldRejectDuplicateCategoryName() {
        when(categoryRepository.existsByNameIgnoreCase("Computación")).thenReturn(true);

        assertThatThrownBy(() -> categoryCommandService.createCategory(new SaveCategoryCommand("Computación", null)))
                .isInstanceOf(DuplicateCategoryNameException.class);
    }

    @Test
    void shouldNotDeleteCategoryThatHasProducts() {
        Category computingCategory = new Category("Computación", null);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(computingCategory));
        when(productRepository.countByCategoryId(1L)).thenReturn(4L);

        assertThatThrownBy(() -> categoryCommandService.deleteCategory(1L))
                .isInstanceOf(CategoryInUseException.class)
                .hasMessageContaining("4 producto(s)");
        verify(categoryRepository, never()).delete(any(Category.class));
    }
}
