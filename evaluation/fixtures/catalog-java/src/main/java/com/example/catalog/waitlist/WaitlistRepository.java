package com.example.catalog.waitlist;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {

    List<Waitlist> findByStatus(String status);

    long countByStatus(String status);
}
