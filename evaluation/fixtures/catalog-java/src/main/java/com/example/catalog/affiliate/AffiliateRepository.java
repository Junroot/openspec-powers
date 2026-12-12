package com.example.catalog.affiliate;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliateRepository extends JpaRepository<Affiliate, Long> {

    List<Affiliate> findByStatus(String status);

    long countByStatus(String status);
}
