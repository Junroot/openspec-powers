package com.example.catalog.tax.history;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TaxRateEventMaintenance {

    private final JdbcTemplate jdbcTemplate;

    public TaxRateEventMaintenance(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public int expireStale(int days) {
        return jdbcTemplate.update(
                "UPDATE tax_rate_events SET status = 'EXPIRED' WHERE status = 'OPEN' AND created_at < DATEADD('DAY', ?, CURRENT_TIMESTAMP)",
                -Math.max(days, 1));
    }
}
