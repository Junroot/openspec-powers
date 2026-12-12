package com.example.catalog.fraud;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudCheckRepository extends JpaRepository<FraudCheck, Long> {

    List<FraudCheck> findByStatus(String status);

    long countByStatus(String status);
}
