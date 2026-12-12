package com.example.catalog.fraud.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudCheckEventRepository extends JpaRepository<FraudCheckEvent, Long> {

    List<FraudCheckEvent> findByStatus(String status);

    long countByStatus(String status);
}
