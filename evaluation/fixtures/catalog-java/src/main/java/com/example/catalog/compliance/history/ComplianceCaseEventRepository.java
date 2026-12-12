package com.example.catalog.compliance.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplianceCaseEventRepository extends JpaRepository<ComplianceCaseEvent, Long> {

    List<ComplianceCaseEvent> findByStatus(String status);

    long countByStatus(String status);
}
