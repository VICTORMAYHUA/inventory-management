package com.inventory.application.dto.view;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryView(
        long totalProducts,
        long totalCategories,
        BigDecimal totalInventoryValue,
        List<ProductView> productsBelowMinimumStock
) {
}
