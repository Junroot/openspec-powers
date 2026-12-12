package com.example.catalog.checkout.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutEventRepository extends JpaRepository<CheckoutEvent, Long> {

    List<CheckoutEvent> findByStatus(String status);

    long countByStatus(String status);
}
