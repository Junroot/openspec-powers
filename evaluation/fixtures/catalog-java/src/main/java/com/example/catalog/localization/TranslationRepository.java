package com.example.catalog.localization;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationRepository extends JpaRepository<Translation, Long> {

    List<Translation> findByStatus(String status);

    long countByStatus(String status);
}
