package com.inventory.application.service.implementation;

import com.inventory.application.dto.view.DashboardSummaryView;
import com.inventory.application.dto.view.ProductView;
import com.inventory.application.mapper.ProductMapper;
import com.inventory.application.service.DashboardService;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImplementation implements DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    public DashboardSummaryView buildDashboardSummary() {
        List<ProductView> productsBelowMinimumStock = productRepository.findProductsBelowMinimumStock().stream()
                .map(productMapper::toProductView)
                .toList();

        return new DashboardSummaryView(
                productRepository.count(),
                categoryRepository.count(),
                productRepository.calculateTotalInventoryValue(),
                productsBelowMinimumStock);
    }
}
