package com.example.catalog.survey.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveySettingRepository extends JpaRepository<SurveySetting, Long> {

    List<SurveySetting> findByStatus(String status);

    long countByStatus(String status);
}
