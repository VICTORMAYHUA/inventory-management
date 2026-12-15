package com.inventory.application.service.implementation;

import com.inventory.application.dto.command.ProductSearchCriteria;
import com.inventory.application.dto.view.PageView;
import com.inventory.application.dto.view.ProductView;
import com.inventory.application.mapper.ProductMapper;
import com.inventory.application.service.ProductQueryService;
import com.inventory.domain.exception.ProductNotFoundException;
import com.inventory.domain.model.Product;
import com.inventory.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductQueryServiceImplementation implements ProductQueryService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public PageView<ProductView> searchProducts(ProductSearchCriteria productSearchCriteria) {
        Pageable pageRequest = PageRequest.of(
                productSearchCriteria.pageNumber(),
                productSearchCriteria.pageSize(),
                Sort.by(Sort.Direction.ASC, "name"));

        Page<Product> productPage = productSearchCriteria.hasCategoryFilter()
                ? productRepository.searchProductsInCategory(
                        productSearchCriteria.searchText(), productSearchCriteria.categoryIdentifier(), pageRequest)
                : productRepository.searchProducts(productSearchCriteria.searchText(), pageRequest);

        return PageView.fromPage(productPage, productMapper::toProductView);
    }

    @Override
    public ProductView findProductById(Long productIdentifier) {
        return productRepository.findWithCategoryById(productIdentifier)
                .map(productMapper::toProductView)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
    }
}
