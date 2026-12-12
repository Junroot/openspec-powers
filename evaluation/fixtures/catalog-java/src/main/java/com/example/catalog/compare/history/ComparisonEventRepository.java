package com.example.catalog.compare.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComparisonEventRepository extends JpaRepository<ComparisonEvent, Long> {

    List<ComparisonEvent> findByStatus(String status);

    long countByStatus(String status);
}
