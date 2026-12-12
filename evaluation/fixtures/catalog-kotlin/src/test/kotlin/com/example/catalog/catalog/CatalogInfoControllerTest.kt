package com.example.catalog.catalog

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class CatalogInfoControllerTest(@Autowired val mvc: MockMvc) {

    @Test
    fun infoShowsTheTitle() {
        mvc.perform(get("/catalog"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Item List"))
    }

    @Test
    fun statsCountCatalogRecords() {
        mvc.perform(get("/catalog/stats"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.items").isNumber)
            .andExpect(jsonPath("$.categories").isNumber)
            .andExpect(jsonPath("$.suppliers").isNumber)
    }
}
