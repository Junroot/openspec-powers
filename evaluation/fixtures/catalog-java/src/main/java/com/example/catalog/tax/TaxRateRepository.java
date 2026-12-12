package com.example.catalog.tax;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {

    List<TaxRate> findByStatus(String status);

    long countByStatus(String status);
}
