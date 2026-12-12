package com.example.catalog.search.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchQueryEventRepository extends JpaRepository<SearchQueryEvent, Long> {

    List<SearchQueryEvent> findByStatus(String status);

    long countByStatus(String status);
}
