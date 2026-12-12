package com.example.catalog.loyalty;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyRepository extends JpaRepository<Loyalty, Long> {

    List<Loyalty> findByStatus(String status);

    long countByStatus(String status);
}
