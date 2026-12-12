package com.example.catalog.label;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PrintLabelMaintenance {

    private final JdbcTemplate jdbcTemplate;

    public PrintLabelMaintenance(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public int expireStale(int days) {
        return jdbcTemplate.update(
                "UPDATE print_labels SET status = 'EXPIRED' WHERE status = 'OPEN' AND created_at < DATEADD('DAY', ?, CURRENT_TIMESTAMP)",
                -Math.max(days, 1));
    }
}
