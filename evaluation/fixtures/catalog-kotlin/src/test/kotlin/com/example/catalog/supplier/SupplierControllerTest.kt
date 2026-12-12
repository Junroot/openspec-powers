package com.example.catalog.supplier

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
class SupplierControllerTest(@Autowired val mvc: MockMvc) {

    @Test
    fun createThenRejectDuplicateName() {
        val body = """{"name":"Hanbit Paper","contactEmail":"sales@hanbit.example"}"""
        mvc.perform(post("/suppliers").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.contactEmail").value("sales@hanbit.example"))

        mvc.perform(post("/suppliers").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun missingSupplierIs404() {
        mvc.perform(get("/suppliers/999999")).andExpect(status().isNotFound)
    }
}
