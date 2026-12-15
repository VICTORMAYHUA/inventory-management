package com.inventory.presentation.controller;

import com.inventory.application.dto.command.ProductSearchCriteria;
import com.inventory.application.dto.view.ProductView;
import com.inventory.application.service.CategoryQueryService;
import com.inventory.application.service.ProductCommandService;
import com.inventory.application.service.ProductQueryService;
import com.inventory.domain.exception.BusinessRuleViolationException;
import com.inventory.presentation.form.ProductForm;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pantallas de productos. Solo traduce peticiones web a llamadas de servicio; no contiene reglas de negocio.
 */
@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private static final int PRODUCTS_PER_PAGE = 10;
    private static final String PRODUCT_LIST_VIEW = "products/list";
    private static final String PRODUCT_DETAIL_VIEW = "products/detail";
    private static final String PRODUCT_FORM_VIEW = "products/form";
    private static final String REDIRECT_TO_PRODUCT_LIST = "redirect:/products";

    private final ProductQueryService productQueryService;
    private final ProductCommandService productCommandService;
    private final CategoryQueryService categoryQueryService;

    @GetMapping
    public String listProducts(@RequestParam(name = "search", defaultValue = "") String searchText,
                               @RequestParam(name = "category", required = false) Long selectedCategoryIdentifier,
                               @RequestParam(name = "page", defaultValue = "0") int requestedPageNumber,
                               Model model) {
        ProductSearchCriteria productSearchCriteria = new ProductSearchCriteria(
                searchText, selectedCategoryIdentifier, requestedPageNumber, PRODUCTS_PER_PAGE);

        model.addAttribute("productPage", productQueryService.searchProducts(productSearchCriteria));
        model.addAttribute("availableCategories", categoryQueryService.findAllCategories());
        model.addAttribute("searchText", productSearchCriteria.searchText());
        model.addAttribute("selectedCategoryIdentifier", selectedCategoryIdentifier);
        return PRODUCT_LIST_VIEW;
    }

    @GetMapping("/{productIdentifier}")
    public String showProductDetail(@PathVariable Long productIdentifier, Model model) {
        model.addAttribute("product", productQueryService.findProductById(productIdentifier));
        return PRODUCT_DETAIL_VIEW;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        prepareFormModel(model, new ProductForm(), null);
        return PRODUCT_FORM_VIEW;
    }

    @PostMapping
    public String createProduct(@Valid @ModelAttribute("productForm") ProductForm productForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, productForm, null);
            return PRODUCT_FORM_VIEW;
        }
        try {
            ProductView createdProduct = productCommandService.createProduct(productForm.toCommand());
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE,
                    "Producto \"" + createdProduct.name() + "\" creado correctamente");
            return "redirect:/products/" + createdProduct.productIdentifier();
        } catch (BusinessRuleViolationException businessRuleViolation) {
            bindingResult.reject("businessRule", businessRuleViolation.getMessage());
            prepareFormModel(model, productForm, null);
            return PRODUCT_FORM_VIEW;
        }
    }

    @GetMapping("/{productIdentifier}/edit")
    public String showEditForm(@PathVariable Long productIdentifier, Model model) {
        ProductView existingProduct = productQueryService.findProductById(productIdentifier);
        prepareFormModel(model, ProductForm.fromView(existingProduct), productIdentifier);
        return PRODUCT_FORM_VIEW;
    }

    @PostMapping("/{productIdentifier}")
    public String updateProduct(@PathVariable Long productIdentifier,
                                @Valid @ModelAttribute("productForm") ProductForm productForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, productForm, productIdentifier);
            return PRODUCT_FORM_VIEW;
        }
        try {
            ProductView updatedProduct = productCommandService.updateProduct(productIdentifier, productForm.toCommand());
            redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE,
                    "Producto \"" + updatedProduct.name() + "\" actualizado correctamente");
            return "redirect:/products/" + productIdentifier;
        } catch (BusinessRuleViolationException businessRuleViolation) {
            bindingResult.reject("businessRule", businessRuleViolation.getMessage());
            prepareFormModel(model, productForm, productIdentifier);
            return PRODUCT_FORM_VIEW;
        }
    }

    @PostMapping("/{productIdentifier}/delete")
    public String deleteProduct(@PathVariable Long productIdentifier, RedirectAttributes redirectAttributes) {
        productCommandService.deleteProduct(productIdentifier);
        redirectAttributes.addFlashAttribute(FlashMessageAttributes.SUCCESS_MESSAGE, "Producto eliminado correctamente");
        return REDIRECT_TO_PRODUCT_LIST;
    }

    private void prepareFormModel(Model model, ProductForm productForm, Long editedProductIdentifier) {
        boolean editingExistingProduct = editedProductIdentifier != null;
        model.addAttribute("productForm", productForm);
        model.addAttribute("availableCategories", categoryQueryService.findAllCategories());
        model.addAttribute("editingExistingProduct", editingExistingProduct);
        model.addAttribute("editedProductIdentifier", editedProductIdentifier);
        model.addAttribute("formActionUrl", editingExistingProduct
                ? "/products/" + editedProductIdentifier
                : "/products");
    }
}
