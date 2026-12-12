package com.example.catalog.giftcard.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftCardSettingRepository extends JpaRepository<GiftCardSetting, Long> {

    List<GiftCardSetting> findByStatus(String status);

    long countByStatus(String status);
}
