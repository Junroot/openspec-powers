package com.example.catalog.survey.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyEventRepository extends JpaRepository<SurveyEvent, Long> {

    List<SurveyEvent> findByStatus(String status);

    long countByStatus(String status);
}
