package com.example.catalog.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PricingTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    BulkRepricer bulkRepricer;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void markupRaisesPricesAndRoundsDown() {
        jdbcTemplate.update("DELETE FROM catalog_items WHERE id = ?", 301L);
        jdbcTemplate.update(
                "INSERT INTO catalog_items (id, name, price_cents, updated_at) VALUES (?, ?, ?, CURRENT_TIMESTAMP)",
                301L, "Bolt", 999L);

        int updated = bulkRepricer.applyMarkup(5);

        assertThat(updated).isGreaterThanOrEqualTo(1);
        Long price = jdbcTemplate.queryForObject(
                "SELECT price_cents FROM catalog_items WHERE id = ?", Long.class, 301L);
        assertThat(price).isEqualTo(1048);
    }

    @Test
    void quoteAppliesVolumeDiscount() throws Exception {
        mvc.perform(get("/pricing/quote").param("unitPriceCents", "1000").param("quantity", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountPercent").value(5))
                .andExpect(jsonPath("$.totalCents").value(9500));
    }

    @Test
    void quoteRejectsZeroQuantity() throws Exception {
        mvc.perform(get("/pricing/quote").param("unitPriceCents", "1000").param("quantity", "0"))
                .andExpect(status().isBadRequest());
    }
}
