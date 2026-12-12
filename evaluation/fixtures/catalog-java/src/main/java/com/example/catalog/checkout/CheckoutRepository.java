package com.example.catalog.checkout;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutRepository extends JpaRepository<Checkout, Long> {

    List<Checkout> findByStatus(String status);

    long countByStatus(String status);
}
