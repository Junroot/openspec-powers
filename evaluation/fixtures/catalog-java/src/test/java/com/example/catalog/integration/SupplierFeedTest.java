package com.example.catalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.catalog.integration.feed.SupplierFeedListener;
import com.example.catalog.integration.feed.SupplierFeedRecord;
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
class SupplierFeedTest {

    @Autowired
    SupplierFeedListener listener;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    MockMvc mvc;

    @Test
    void recordUpdatesKnownItem() {
        itemRepository.save(new Item(201L, "Old name", 100, Instant.parse("2026-01-01T00:00:00Z")));

        listener.onFeed(new SupplierFeedRecord(201L, "New name", 250));

        Item item = itemRepository.findById(201L).orElseThrow();
        assertThat(item.getName()).isEqualTo("New name");
        assertThat(item.getPriceCents()).isEqualTo(250);
        assertThat(item.getUpdatedAt()).isAfter(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void recordForUnknownItemIsSkipped() throws Exception {
        listener.onFeed(new SupplierFeedRecord(999201L, "Ghost", 1));

        assertThat(itemRepository.findById(999201L)).isEmpty();
        mvc.perform(get("/integration/feed/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skipped").isNumber());
    }
}
