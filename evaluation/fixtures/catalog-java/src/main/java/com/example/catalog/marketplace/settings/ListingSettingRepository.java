package com.example.catalog.marketplace.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingSettingRepository extends JpaRepository<ListingSetting, Long> {

    List<ListingSetting> findByStatus(String status);

    long countByStatus(String status);
}
