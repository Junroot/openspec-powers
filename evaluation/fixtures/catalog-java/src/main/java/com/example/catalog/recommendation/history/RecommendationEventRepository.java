package com.example.catalog.recommendation.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationEventRepository extends JpaRepository<RecommendationEvent, Long> {

    List<RecommendationEvent> findByStatus(String status);

    long countByStatus(String status);
}
