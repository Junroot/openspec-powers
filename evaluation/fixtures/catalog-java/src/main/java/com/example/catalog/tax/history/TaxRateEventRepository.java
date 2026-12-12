package com.example.catalog.tax.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateEventRepository extends JpaRepository<TaxRateEvent, Long> {

    List<TaxRateEvent> findByStatus(String status);

    long countByStatus(String status);
}
