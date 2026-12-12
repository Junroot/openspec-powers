package com.example.catalog.review.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewSettingRepository extends JpaRepository<ReviewSetting, Long> {

    List<ReviewSetting> findByStatus(String status);

    long countByStatus(String status);
}
