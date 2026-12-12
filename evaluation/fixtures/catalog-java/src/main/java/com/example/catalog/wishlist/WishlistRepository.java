package com.example.catalog.wishlist;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByStatus(String status);

    long countByStatus(String status);
}
