package com.example.catalog.banner.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerEventRepository extends JpaRepository<BannerEvent, Long> {

    List<BannerEvent> findByStatus(String status);

    long countByStatus(String status);
}
