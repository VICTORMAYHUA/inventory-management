package com.inventory.infrastructure.configuration;

import com.inventory.domain.model.Category;
import com.inventory.domain.model.Product;
import com.inventory.domain.model.UserAccount;
import com.inventory.domain.model.UserRole;
import com.inventory.infrastructure.persistence.CategoryRepository;
import com.inventory.infrastructure.persistence.ProductRepository;
import com.inventory.infrastructure.persistence.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Crea los usuarios iniciales y, si se pide, un inventario de ejemplo. Nunca duplica datos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InitialDataLoader implements ApplicationRunner {

    private final InitialDataProperties initialDataProperties;
    private final UserAccountRepository userAccountRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments applicationArguments) {
        createUserIfConfigured(initialDataProperties.administratorUsername(),
                initialDataProperties.administratorPassword(), "Administrador del inventario", UserRole.ADMIN);
        createUserIfConfigured(initialDataProperties.viewerUsername(),
                initialDataProperties.viewerPassword(), "Consultor del inventario", UserRole.VIEWER);

        if (initialDataProperties.loadSampleInventory() && categoryRepository.count() == 0) {
            loadSampleInventory();
        }
    }

    private void createUserIfConfigured(String username, String rawPassword, String fullName, UserRole userRole) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            log.warn("Usuario con rol {} no configurado: falta nombre o contraseña", userRole);
            return;
        }
        if (userAccountRepository.existsByUsername(username)) {
            return;
        }
        userAccountRepository.save(new UserAccount(username, fullName, passwordEncoder.encode(rawPassword), userRole));
        log.info("Usuario inicial creado: {} ({})", username, userRole);
    }

    private void loadSampleInventory() {
        Category computingCategory = categoryRepository.save(
                new Category("Computación", "Laptops, monitores y accesorios"));
        Category officeSuppliesCategory = categoryRepository.save(
                new Category("Útiles de oficina", "Papelería y artículos de escritorio"));

        productRepository.save(new Product("LAP-001", "Laptop 14 pulgadas", "16 GB RAM, 512 GB SSD",
                new BigDecimal("3299.90"), 12, 5, computingCategory));
        productRepository.save(new Product("MON-027", "Monitor 27 pulgadas", "Resolución 2K, 75 Hz",
                new BigDecimal("899.00"), 3, 4, computingCategory));
        productRepository.save(new Product("MOU-010", "Mouse inalámbrico", "Receptor USB, 1600 DPI",
                new BigDecimal("59.90"), 40, 10, computingCategory));
        productRepository.save(new Product("PAP-A4", "Paquete de papel A4", "500 hojas de 75 g",
                new BigDecimal("18.50"), 8, 20, officeSuppliesCategory));
        productRepository.save(new Product("BOL-AZ", "Caja de bolígrafos azules", "Caja de 12 unidades",
                new BigDecimal("12.00"), 25, 6, officeSuppliesCategory));

        log.info("Inventario de ejemplo cargado");
    }
}
