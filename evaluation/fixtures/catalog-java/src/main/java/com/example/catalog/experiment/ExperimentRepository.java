package com.example.catalog.experiment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperimentRepository extends JpaRepository<Experiment, Long> {

    List<Experiment> findByStatus(String status);

    long countByStatus(String status);
}
