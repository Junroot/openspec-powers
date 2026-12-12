package com.example.catalog.audit.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryEventRepository extends JpaRepository<AuditEntryEvent, Long> {

    List<AuditEntryEvent> findByStatus(String status);

    long countByStatus(String status);
}
