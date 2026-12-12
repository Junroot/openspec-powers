package com.example.catalog.alert;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {

    List<StockAlert> findByStatus(String status);

    long countByStatus(String status);
}
