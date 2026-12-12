package com.example.catalog.banner;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findByStatus(String status);

    long countByStatus(String status);
}
