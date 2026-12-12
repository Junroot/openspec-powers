package com.example.catalog.checkout.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutSettingRepository extends JpaRepository<CheckoutSetting, Long> {

    List<CheckoutSetting> findByStatus(String status);

    long countByStatus(String status);
}
