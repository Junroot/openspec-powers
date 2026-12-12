package com.example.catalog.item;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ItemRepository itemRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Test
    void getReturnsItem() throws Exception {
        itemRepository.save(new Item(101L, "Widget", 1500, Instant.parse("2026-01-02T03:04:05Z")));

        mvc.perform(get("/items/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.priceCents").value(1500))
                .andExpect(jsonPath("$.updatedAt").value("2026-01-02T03:04:05Z"));
    }

    @Test
    void getMissingItemIs404() throws Exception {
        mvc.perform(get("/items/999999")).andExpect(status().isNotFound());
    }

    @Test
    void putUpdatesItem() throws Exception {
        itemRepository.save(new Item(102L, "Gadget", 500, Instant.parse("2026-01-02T03:04:05Z")));

        mvc.perform(put("/items/102")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Gadget Pro\",\"priceCents\":900}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gadget Pro"))
                .andExpect(jsonPath("$.priceCents").value(900));

        mvc.perform(get("/items/102"))
                .andExpect(jsonPath("$.name").value("Gadget Pro"));
    }

    @Test
    void putMissingItemIs404() throws Exception {
        mvc.perform(put("/items/999998")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Nothing\",\"priceCents\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void itemPriceAppliesCategoryDiscount() throws Exception {
        Category category = new Category("Seasonal", null);
        category.changeDiscount(15);
        long categoryId = categoryRepository.save(category).getId();
        itemRepository.save(new Item(103L, "Lantern", 1000, Instant.parse("2026-01-02T03:04:05Z"), categoryId));

        mvc.perform(get("/items/103"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priceCents").value(850));
    }

    @Test
    void itemWithoutCategoryShowsListPrice() throws Exception {
        itemRepository.save(new Item(104L, "Bucket", 1000, Instant.parse("2026-01-02T03:04:05Z")));

        mvc.perform(get("/items/104"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priceCents").value(1000));
    }
}
