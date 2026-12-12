package com.example.catalog.featureflag.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagEventRepository extends JpaRepository<FeatureFlagEvent, Long> {

    List<FeatureFlagEvent> findByStatus(String status);

    long countByStatus(String status);
}
