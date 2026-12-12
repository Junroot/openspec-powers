package com.example.catalog.payment.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentEventRepository extends JpaRepository<PaymentEvent, Long> {

    List<PaymentEvent> findByStatus(String status);

    long countByStatus(String status);
}
