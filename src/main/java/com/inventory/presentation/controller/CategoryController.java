package com.inventory.presentation.controller;

import com.inventory.application.dto.view.CategoryView;
import com.inventory.application.service.CategoryCommandService;
import com.inventory.application.service.CategoryQueryService;
import com.inventory.domain.exception.BusinessRuleViolationException;
import com.inventory.presentation.form.CategoryForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pantallas de categorías. Solo traduce peticiones web a llamadas de servicio; no contiene reglas de negocio.
 */
@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private static final String CATEGORY_LIST_VIEW = "categories/list";
    private static final String CATEGORY_FORM_VIEW = "categories/form";
    private static final String REDIRECT_TO_CATEGORY_LIST = "redirect:/categories";

    private final CategoryQueryService categoryQueryService;
    private final CategoryCommandService categoryCommandService;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryQueryService.findAllCategories());
        return CATEGORY_LIST_VIEW;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        prepareFormModel(model, new CategoryForm(), null);
        return CATEGORY_FORM_VIEW;
    }

    @PostMapping
    public String createCategory(@Valid @ModelAttribute("categoryForm") CategoryForm categoryForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, categoryForm, null);
            return CATEGORY_FORM_VIEW;
        }
        try {
            CategoryView createdCategory = categoryCommandService.createCategory(categoryForm.toCommand());
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE,
                    "Categoría \"" + createdCategory.name() + "\" creada correctamente");
            return REDIRECT_TO_CATEGORY_LIST;
        } catch (BusinessRuleViolationException businessRuleViolation) {
            bindingResult.reject("businessRule", businessRuleViolation.getMessage());
            prepareFormModel(model, categoryForm, null);
            return CATEGORY_FORM_VIEW;
        }
    }

    @GetMapping("/{categoryIdentifier}/edit")
    public String showEditForm(@PathVariable Long categoryIdentifier, Model model) {
        CategoryView existingCategory = categoryQueryService.findCategoryById(categoryIdentifier);
        prepareFormModel(model, CategoryForm.fromView(existingCategory), categoryIdentifier);
        return CATEGORY_FORM_VIEW;
    }

    @PostMapping("/{categoryIdentifier}")
    public String updateCategory(@PathVariable Long categoryIdentifier,
                                 @Valid @ModelAttribute("categoryForm") CategoryForm categoryForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, categoryForm, categoryIdentifier);
            return CATEGORY_FORM_VIEW;
        }
        try {
            CategoryView updatedCategory = categoryCommandService.updateCategory(categoryIdentifier, categoryForm.toCommand());
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE,
                    "Categoría \"" + updatedCategory.name() + "\" actualizada correctamente");
            return REDIRECT_TO_CATEGORY_LIST;
        } catch (BusinessRuleViolationException businessRuleViolation) {
            bindingResult.reject("businessRule", businessRuleViolation.getMessage());
            prepareFormModel(model, categoryForm, categoryIdentifier);
            return CATEGORY_FORM_VIEW;
        }
    }

    @PostMapping("/{categoryIdentifier}/delete")
    public String deleteCategory(@PathVariable Long categoryIdentifier, RedirectAttributes redirectAttributes) {
        try {
            categoryCommandService.deleteCategory(categoryIdentifier);
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE, "Categoría eliminada correctamente");
        } catch (BusinessRuleViolationException businessRuleViolation) {
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.ERROR_MESSAGE, businessRuleViolation.getMessage());
        }
        return REDIRECT_TO_CATEGORY_LIST;
    }

    /**
     * El mismo formulario sirve para crear y editar: si hay identificador, se está editando.
     */
    private void prepareFormModel(Model model, CategoryForm categoryForm, Long editedCategoryIdentifier) {
        boolean editingExistingCategory = editedCategoryIdentifier != null;
        model.addAttribute("categoryForm", categoryForm);
        model.addAttribute("editingExistingCategory", editingExistingCategory);
        model.addAttribute("formActionUrl", editingExistingCategory
                ? "/categories/" + editedCategoryIdentifier
                : "/categories");
    }
}
