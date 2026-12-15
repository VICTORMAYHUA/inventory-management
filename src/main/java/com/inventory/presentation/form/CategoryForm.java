package com.inventory.presentation.form;

import com.inventory.application.dto.command.SaveCategoryCommand;
import com.inventory.application.dto.view.CategoryView;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Objeto que se enlaza con el formulario HTML de categorías y concentra sus validaciones.
 */
@Getter
@Setter
@NoArgsConstructor
public class CategoryForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
    private String name;

    @Size(max = 300, message = "La descripción no puede superar los 300 caracteres")
    private String description;

    public static CategoryForm fromView(CategoryView categoryView) {
        CategoryForm categoryForm = new CategoryForm();
        categoryForm.setName(categoryView.name());
        categoryForm.setDescription(categoryView.description());
        return categoryForm;
    }

    public SaveCategoryCommand toCommand() {
        return new SaveCategoryCommand(name, description);
    }
}
