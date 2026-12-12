package com.example.catalog.partner;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerRepository extends JpaRepository<Partner, Long> {

    List<Partner> findByStatus(String status);

    long countByStatus(String status);
}
