package com.example.catalog.returns;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    List<ReturnRequest> findByStatus(String status);

    long countByStatus(String status);
}
