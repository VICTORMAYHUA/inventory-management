package com.inventory.infrastructure.persistence;

import com.inventory.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * El texto de búsqueda nunca es nulo: el servicio envía cadena vacía para "sin filtro".
     */
    @EntityGraph(attributePaths = "category")
    @Query("""
            select product from Product product
            where lower(product.name) like lower(concat('%', :searchText, '%'))
               or lower(product.sku) like lower(concat('%', :searchText, '%'))
            """)
    Page<Product> searchProducts(@Param("searchText") String searchText, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select product from Product product
            where product.category.id = :categoryIdentifier
              and (lower(product.name) like lower(concat('%', :searchText, '%'))
                   or lower(product.sku) like lower(concat('%', :searchText, '%')))
            """)
    Page<Product> searchProductsInCategory(@Param("searchText") String searchText,
                                           @Param("categoryIdentifier") Long categoryIdentifier,
                                           Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findWithCategoryById(Long productIdentifier);

    @EntityGraph(attributePaths = "category")
    @Query("select product from Product product where product.stockQuantity <= product.minimumStockQuantity order by product.stockQuantity asc")
    List<Product> findProductsBelowMinimumStock();

    @Query("select coalesce(sum(product.unitPrice * product.stockQuantity), 0) from Product product")
    BigDecimal calculateTotalInventoryValue();

    boolean existsBySkuIgnoreCase(String productSku);

    boolean existsBySkuIgnoreCaseAndIdNot(String productSku, Long excludedProductIdentifier);

    long countByCategoryId(Long categoryIdentifier);
}
