package com.example.catalog.storefront;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorefrontRepository extends JpaRepository<Storefront, Long> {

    List<Storefront> findByStatus(String status);

    long countByStatus(String status);
}
