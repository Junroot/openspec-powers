package com.example.catalog.risk;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskScoreRepository extends JpaRepository<RiskScore, Long> {

    List<RiskScore> findByStatus(String status);

    long countByStatus(String status);
}
