package com.example.catalog.item;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PriceAdjustmentJob {

    private final JdbcTemplate jdbcTemplate;

    public PriceAdjustmentJob(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void run() {
        jdbcTemplate.update("UPDATE item SET price_cents = price_cents * 105 / 100");
    }
}
