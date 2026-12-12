package com.example.catalog.compliance;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplianceCaseRepository extends JpaRepository<ComplianceCase, Long> {

    List<ComplianceCase> findByStatus(String status);

    long countByStatus(String status);
}
