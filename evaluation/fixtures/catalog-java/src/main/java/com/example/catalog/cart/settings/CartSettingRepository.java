package com.example.catalog.cart.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartSettingRepository extends JpaRepository<CartSetting, Long> {

    List<CartSetting> findByStatus(String status);

    long countByStatus(String status);
}
