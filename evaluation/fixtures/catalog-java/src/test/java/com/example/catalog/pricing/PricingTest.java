package com.example.catalog.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PricingTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    BulkRepricer bulkRepricer;

    @Autowired
    ItemRepository itemRepository;

    @Test
    void markupRaisesPricesAndRoundsDown() {
        itemRepository.save(new Item(301L, "Bolt", 999, Instant.parse("2026-01-01T00:00:00Z")));

        int updated = bulkRepricer.applyMarkup(5);

        assertThat(updated).isGreaterThanOrEqualTo(1);
        assertThat(itemRepository.findById(301L).orElseThrow().getPriceCents()).isEqualTo(1048);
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
