package com.example.catalog.customer;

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
class CustomerControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void createThenRead() throws Exception {
        mvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mina\",\"email\":\"mina@example.com\",\"zone\":\"Asia/Seoul\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").value("Asia/Seoul"));

        mvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mina Two\",\"email\":\"mina@example.com\",\"zone\":\"UTC\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingCustomerIs404() throws Exception {
        mvc.perform(get("/customers/999999")).andExpect(status().isNotFound());
    }
}
