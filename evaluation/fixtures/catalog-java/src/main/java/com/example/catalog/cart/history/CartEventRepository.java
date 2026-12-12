package com.example.catalog.cart.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartEventRepository extends JpaRepository<CartEvent, Long> {

    List<CartEvent> findByStatus(String status);

    long countByStatus(String status);
}
