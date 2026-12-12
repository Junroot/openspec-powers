package com.example.catalog.localization.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationEventRepository extends JpaRepository<TranslationEvent, Long> {

    List<TranslationEvent> findByStatus(String status);

    long countByStatus(String status);
}
