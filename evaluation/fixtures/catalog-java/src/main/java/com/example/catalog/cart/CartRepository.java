package com.example.catalog.cart;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByStatus(String status);

    long countByStatus(String status);
}
