package com.example.catalog.question.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductQuestionEventRepository extends JpaRepository<ProductQuestionEvent, Long> {

    List<ProductQuestionEvent> findByStatus(String status);

    long countByStatus(String status);
}
