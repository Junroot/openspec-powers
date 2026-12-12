package com.example.catalog.seo;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeoEntryRepository extends JpaRepository<SeoEntry, Long> {

    List<SeoEntry> findByStatus(String status);

    long countByStatus(String status);
}
