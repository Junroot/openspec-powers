package com.example.catalog.compare;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComparisonRepository extends JpaRepository<Comparison, Long> {

    List<Comparison> findByStatus(String status);

    long countByStatus(String status);
}
