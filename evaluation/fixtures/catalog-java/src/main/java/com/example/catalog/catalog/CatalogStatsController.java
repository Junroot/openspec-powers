package com.example.catalog.catalog;

import com.example.catalog.category.CategoryRepository;
import com.example.catalog.supplier.SupplierRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogStatsController {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public CatalogStatsController(CategoryRepository categoryRepository, SupplierRepository supplierRepository) {
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @GetMapping("/catalog/stats")
    public CatalogStatsResponse stats() {
        return new CatalogStatsResponse(categoryRepository.count(), supplierRepository.count());
    }
}
