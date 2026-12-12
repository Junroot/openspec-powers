package com.example.catalog.currency.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrencyRateEventRepository extends JpaRepository<CurrencyRateEvent, Long> {

    List<CurrencyRateEvent> findByStatus(String status);

    long countByStatus(String status);
}
