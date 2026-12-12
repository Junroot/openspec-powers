package com.example.catalog.bundle.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BundleEventRepository extends JpaRepository<BundleEvent, Long> {

    List<BundleEvent> findByStatus(String status);

    long countByStatus(String status);
}
