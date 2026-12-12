package com.example.catalog.procurement.settings;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PurchaseRequestSettingMaintenance {

    private final JdbcTemplate jdbcTemplate;

    public PurchaseRequestSettingMaintenance(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public int expireStale(int days) {
        return jdbcTemplate.update(
                "UPDATE purchase_request_settings SET status = 'EXPIRED' WHERE status = 'OPEN' AND created_at < DATEADD('DAY', ?, CURRENT_TIMESTAMP)",
                -Math.max(days, 1));
    }
}
