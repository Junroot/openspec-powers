package com.example.catalog.alert.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAlertEventRepository extends JpaRepository<StockAlertEvent, Long> {

    List<StockAlertEvent> findByStatus(String status);

    long countByStatus(String status);
}
