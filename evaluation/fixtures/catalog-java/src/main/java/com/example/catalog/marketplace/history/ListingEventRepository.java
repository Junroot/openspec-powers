package com.example.catalog.marketplace.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingEventRepository extends JpaRepository<ListingEvent, Long> {

    List<ListingEvent> findByStatus(String status);

    long countByStatus(String status);
}
