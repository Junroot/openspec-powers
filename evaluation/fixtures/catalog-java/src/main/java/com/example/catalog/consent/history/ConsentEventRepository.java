package com.example.catalog.consent.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentEventRepository extends JpaRepository<ConsentEvent, Long> {

    List<ConsentEvent> findByStatus(String status);

    long countByStatus(String status);
}
