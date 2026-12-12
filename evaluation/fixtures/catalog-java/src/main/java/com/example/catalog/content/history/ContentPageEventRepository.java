package com.example.catalog.content.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentPageEventRepository extends JpaRepository<ContentPageEvent, Long> {

    List<ContentPageEvent> findByStatus(String status);

    long countByStatus(String status);
}
