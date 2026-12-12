package com.example.catalog.marketplace;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    List<Listing> findByStatus(String status);

    long countByStatus(String status);
}
