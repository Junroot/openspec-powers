package com.example.catalog.risk.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskScoreEventRepository extends JpaRepository<RiskScoreEvent, Long> {

    List<RiskScoreEvent> findByStatus(String status);

    long countByStatus(String status);
}
