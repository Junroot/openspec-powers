package com.example.catalog.waitlist.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitlistEventRepository extends JpaRepository<WaitlistEvent, Long> {

    List<WaitlistEvent> findByStatus(String status);

    long countByStatus(String status);
}
