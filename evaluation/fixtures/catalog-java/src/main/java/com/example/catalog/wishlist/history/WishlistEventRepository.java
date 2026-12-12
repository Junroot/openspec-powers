package com.example.catalog.wishlist.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistEventRepository extends JpaRepository<WishlistEvent, Long> {

    List<WishlistEvent> findByStatus(String status);

    long countByStatus(String status);
}
