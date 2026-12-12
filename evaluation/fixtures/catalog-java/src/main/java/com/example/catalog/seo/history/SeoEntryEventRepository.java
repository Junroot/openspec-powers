package com.example.catalog.seo.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeoEntryEventRepository extends JpaRepository<SeoEntryEvent, Long> {

    List<SeoEntryEvent> findByStatus(String status);

    long countByStatus(String status);
}
