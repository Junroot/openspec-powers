package com.example.catalog.content;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentPageRepository extends JpaRepository<ContentPage, Long> {

    List<ContentPage> findByStatus(String status);

    long countByStatus(String status);
}
