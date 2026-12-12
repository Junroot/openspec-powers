package com.example.catalog.customer

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerControllerTest(@Autowired val mvc: MockMvc) {

    @Test
    fun createThenRead() {
        mvc.perform(
            post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Mina","email":"mina@example.com","zone":"Asia/Seoul"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.zone").value("Asia/Seoul"))

        mvc.perform(
            post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Mina Two","email":"mina@example.com"}"""),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun missingCustomerIs404() {
        mvc.perform(get("/customers/999999")).andExpect(status().isNotFound)
    }
}
