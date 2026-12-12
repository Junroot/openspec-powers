package com.example.catalog.review.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewEventRepository extends JpaRepository<ReviewEvent, Long> {

    List<ReviewEvent> findByStatus(String status);

    long countByStatus(String status);
}
