package com.example.catalog.storefront.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorefrontEventRepository extends JpaRepository<StorefrontEvent, Long> {

    List<StorefrontEvent> findByStatus(String status);

    long countByStatus(String status);
}
