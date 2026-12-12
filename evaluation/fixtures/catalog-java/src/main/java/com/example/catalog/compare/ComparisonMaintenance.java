package com.example.catalog.compare;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ComparisonMaintenance {

    private final JdbcTemplate jdbcTemplate;

    public ComparisonMaintenance(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public int expireStale(int days) {
        return jdbcTemplate.update(
                "UPDATE comparisons SET status = 'EXPIRED' WHERE status = 'OPEN' AND created_at < DATEADD('DAY', ?, CURRENT_TIMESTAMP)",
                -Math.max(days, 1));
    }
}
