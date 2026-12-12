package com.example.catalog.analytics.settings;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsEventSettingCatalogStats {

    private final JdbcTemplate jdbcTemplate;

    public AnalyticsEventSettingCatalogStats(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long countItemsFrom(long minPriceCents) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM catalog_items WHERE price_cents >= ?", Long.class, minPriceCents);
        return count == null ? 0 : count;
    }
}
