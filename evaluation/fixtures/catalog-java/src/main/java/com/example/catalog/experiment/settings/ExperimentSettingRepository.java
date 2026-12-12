package com.example.catalog.experiment.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperimentSettingRepository extends JpaRepository<ExperimentSetting, Long> {

    List<ExperimentSetting> findByStatus(String status);

    long countByStatus(String status);
}
