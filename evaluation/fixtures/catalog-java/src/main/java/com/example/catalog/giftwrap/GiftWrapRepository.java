package com.example.catalog.giftwrap;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftWrapRepository extends JpaRepository<GiftWrap, Long> {

    List<GiftWrap> findByStatus(String status);

    long countByStatus(String status);
}
