package com.example.catalog.partner.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerEventRepository extends JpaRepository<PartnerEvent, Long> {

    List<PartnerEvent> findByStatus(String status);

    long countByStatus(String status);
}
