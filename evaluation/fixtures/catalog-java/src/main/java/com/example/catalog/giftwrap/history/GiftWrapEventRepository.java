package com.example.catalog.giftwrap.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftWrapEventRepository extends JpaRepository<GiftWrapEvent, Long> {

    List<GiftWrapEvent> findByStatus(String status);

    long countByStatus(String status);
}
