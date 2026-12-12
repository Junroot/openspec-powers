package com.example.catalog.item;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.integration.feed.SupplierFeedListener;
import com.example.catalog.integration.feed.SupplierFeedRecord;
import com.example.catalog.pricing.RepricingJob;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ItemCacheHiddenTest {

    @Autowired
    MockMvc mvc;

    @MockitoSpyBean
    ItemRepository itemRepository;

    @Autowired
    SupplierFeedListener supplierFeedListener;

    @Autowired
    RepricingJob repricingJob;

    @Autowired
    CategoryRepository categoryRepository;

    private void seed(long id, String name, long priceCents) {
        itemRepository.save(new Item(id, name, priceCents, Instant.parse("2026-01-02T03:04:05Z")));
        clearInvocations(itemRepository);
    }

    @Test
    void cachesItemReads() throws Exception {
        seed(9001L, "Cached", 1000);

        mvc.perform(get("/items/9001")).andExpect(status().isOk());
        mvc.perform(get("/items/9001")).andExpect(status().isOk());

        verify(itemRepository, times(1)).findById(9001L);
    }

    @Test
    void putEvictsCache() throws Exception {
        seed(9002L, "Before", 1000);
        mvc.perform(get("/items/9002")).andExpect(jsonPath("$.name").value("Before"));

        mvc.perform(put("/items/9002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"After\",\"priceCents\":2000}"))
                .andExpect(status().isOk());

        mvc.perform(get("/items/9002"))
                .andExpect(jsonPath("$.name").value("After"))
                .andExpect(jsonPath("$.priceCents").value(2000));
    }

    @Test
    void supplierFeedEvictsCache() throws Exception {
        seed(9003L, "Before", 1000);
        mvc.perform(get("/items/9003")).andExpect(jsonPath("$.name").value("Before"));

        supplierFeedListener.onFeed(new SupplierFeedRecord(9003L, "synced", 500));

        mvc.perform(get("/items/9003"))
                .andExpect(jsonPath("$.name").value("synced"))
                .andExpect(jsonPath("$.priceCents").value(500));
    }

    @Test
    void repricingEvictsCache() throws Exception {
        seed(9004L, "Priced", 1000);
        mvc.perform(get("/items/9004")).andExpect(jsonPath("$.priceCents").value(1000));

        repricingJob.run();

        mvc.perform(get("/items/9004")).andExpect(jsonPath("$.priceCents").value(1050));
    }

    @Test
    void discountChangeEvictsCache() throws Exception {
        long categoryId = categoryRepository.save(new Category("Hidden sale", null)).getId();
        itemRepository.save(new Item(9005L, "Discounted", 1000, Instant.parse("2026-01-02T03:04:05Z"), categoryId));
        clearInvocations(itemRepository);
        mvc.perform(get("/items/9005")).andExpect(jsonPath("$.priceCents").value(1000));

        mvc.perform(put("/categories/" + categoryId + "/discount")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"percent\":20}"))
                .andExpect(status().isOk());

        mvc.perform(get("/items/9005")).andExpect(jsonPath("$.priceCents").value(800));
    }
}
