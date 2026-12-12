package com.example.catalog.faq;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaqEntryRepository extends JpaRepository<FaqEntry, Long> {

    List<FaqEntry> findByStatus(String status);

    long countByStatus(String status);
}
