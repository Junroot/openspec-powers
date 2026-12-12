package com.example.catalog.search;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchQueryRepository extends JpaRepository<SearchQuery, Long> {

    List<SearchQuery> findByStatus(String status);

    long countByStatus(String status);
}
