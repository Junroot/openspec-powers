package com.example.catalog.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogInfoControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void titleComesFromMessages() throws Exception {
        mvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Item List"));
    }

    @Test
    void statsCountCategoriesAndSuppliers() throws Exception {
        mvc.perform(get("/catalog/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories").isNumber())
                .andExpect(jsonPath("$.suppliers").isNumber());
    }
}
