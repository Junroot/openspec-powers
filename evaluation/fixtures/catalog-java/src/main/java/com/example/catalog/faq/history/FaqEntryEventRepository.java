package com.example.catalog.faq.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqEntryEventRepository extends JpaRepository<FaqEntryEvent, Long> {

    List<FaqEntryEvent> findByStatus(String status);

    long countByStatus(String status);
}
