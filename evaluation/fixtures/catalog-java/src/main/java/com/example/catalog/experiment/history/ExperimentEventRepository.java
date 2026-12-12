package com.example.catalog.experiment.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperimentEventRepository extends JpaRepository<ExperimentEvent, Long> {

    List<ExperimentEvent> findByStatus(String status);

    long countByStatus(String status);
}
