package com.example.catalog.payment.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentSettingRepository extends JpaRepository<PaymentSetting, Long> {

    List<PaymentSetting> findByStatus(String status);

    long countByStatus(String status);
}
