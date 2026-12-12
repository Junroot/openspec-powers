package com.example.catalog.currency;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    List<CurrencyRate> findByStatus(String status);

    long countByStatus(String status);
}
