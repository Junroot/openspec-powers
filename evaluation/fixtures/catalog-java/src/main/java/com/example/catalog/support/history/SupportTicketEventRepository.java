package com.example.catalog.support.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketEventRepository extends JpaRepository<SupportTicketEvent, Long> {

    List<SupportTicketEvent> findByStatus(String status);

    long countByStatus(String status);
}
