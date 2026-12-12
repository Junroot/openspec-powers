package com.example.catalog.preorder;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreorderRepository extends JpaRepository<Preorder, Long> {

    List<Preorder> findByStatus(String status);

    long countByStatus(String status);
}
