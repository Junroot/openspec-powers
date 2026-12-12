package com.example.catalog.survey;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyRepository extends JpaRepository<Survey, Long> {

    List<Survey> findByStatus(String status);

    long countByStatus(String status);
}
