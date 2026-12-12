package com.example.catalog.bundle;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BundleRepository extends JpaRepository<Bundle, Long> {

    List<Bundle> findByStatus(String status);

    long countByStatus(String status);
}
