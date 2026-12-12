package com.example.catalog.campaign.settings;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CampaignSettingCatalogStats {

    private final JdbcTemplate jdbcTemplate;

    public CampaignSettingCatalogStats(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long countItemsFrom(long minPriceCents) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM catalog_items WHERE price_cents >= ?", Long.class, minPriceCents);
        return count == null ? 0 : count;
    }
}
