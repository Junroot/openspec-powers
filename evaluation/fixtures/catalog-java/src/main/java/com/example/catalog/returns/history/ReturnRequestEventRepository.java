package com.example.catalog.returns.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRequestEventRepository extends JpaRepository<ReturnRequestEvent, Long> {

    List<ReturnRequestEvent> findByStatus(String status);

    long countByStatus(String status);
}
