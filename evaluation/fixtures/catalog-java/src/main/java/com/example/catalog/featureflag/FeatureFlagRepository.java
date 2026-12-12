package com.example.catalog.featureflag;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

    List<FeatureFlag> findByStatus(String status);

    long countByStatus(String status);
}
