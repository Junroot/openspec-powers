package com.example.catalog.preorder.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreorderEventRepository extends JpaRepository<PreorderEvent, Long> {

    List<PreorderEvent> findByStatus(String status);

    long countByStatus(String status);
}
