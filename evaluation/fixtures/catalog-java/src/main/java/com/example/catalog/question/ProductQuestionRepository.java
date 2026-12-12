package com.example.catalog.question;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductQuestionRepository extends JpaRepository<ProductQuestion, Long> {

    List<ProductQuestion> findByStatus(String status);

    long countByStatus(String status);
}
