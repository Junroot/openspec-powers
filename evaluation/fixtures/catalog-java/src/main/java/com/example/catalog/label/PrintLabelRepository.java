package com.example.catalog.label;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrintLabelRepository extends JpaRepository<PrintLabel, Long> {

    List<PrintLabel> findByStatus(String status);

    long countByStatus(String status);
}
