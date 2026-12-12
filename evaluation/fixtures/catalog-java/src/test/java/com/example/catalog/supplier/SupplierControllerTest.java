package com.example.catalog.supplier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SupplierControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void createdSupplierIsListed() throws Exception {
        mvc.perform(post("/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Acme Parts\",\"contactEmail\":\"sales@acme.example\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Acme Parts"));

        mvc.perform(get("/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='Acme Parts')]").isNotEmpty());
    }

    @Test
    void missingSupplierIs404() throws Exception {
        mvc.perform(get("/suppliers/999999")).andExpect(status().isNotFound());
    }
}
