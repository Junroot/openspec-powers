package com.example.catalog.returns.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRequestSettingRepository extends JpaRepository<ReturnRequestSetting, Long> {

    List<ReturnRequestSetting> findByStatus(String status);

    long countByStatus(String status);
}
