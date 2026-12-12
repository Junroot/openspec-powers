package com.example.catalog.wishlist.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistSettingRepository extends JpaRepository<WishlistSetting, Long> {

    List<WishlistSetting> findByStatus(String status);

    long countByStatus(String status);
}
