package com.example.catalog.rating.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingSummaryEventRepository extends JpaRepository<RatingSummaryEvent, Long> {

    List<RatingSummaryEvent> findByStatus(String status);

    long countByStatus(String status);
}
