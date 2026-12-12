package com.example.catalog.rating;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingSummaryRepository extends JpaRepository<RatingSummary, Long> {

    List<RatingSummary> findByStatus(String status);

    long countByStatus(String status);
}
