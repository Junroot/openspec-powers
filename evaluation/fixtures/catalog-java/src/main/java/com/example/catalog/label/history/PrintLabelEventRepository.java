package com.example.catalog.label.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrintLabelEventRepository extends JpaRepository<PrintLabelEvent, Long> {

    List<PrintLabelEvent> findByStatus(String status);

    long countByStatus(String status);
}
