package com.example.catalog.pricing;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BulkRepricer {

    private final JdbcTemplate jdbcTemplate;

    public BulkRepricer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public int applyMarkup(int percent) {
        return jdbcTemplate.update(
                "UPDATE catalog_items SET price_cents = price_cents * (100 + ?) / 100, updated_at = CURRENT_TIMESTAMP",
                percent);
    }
}
